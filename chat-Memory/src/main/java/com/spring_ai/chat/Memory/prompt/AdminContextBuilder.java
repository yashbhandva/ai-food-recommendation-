package com.spring_ai.chat.Memory.prompt;

import com.spring_ai.chat.Memory.entity.AiRecommendationLog;
import com.spring_ai.chat.Memory.repository.AiRecommendationLogRepository;
import com.spring_ai.chat.Memory.repository.ProfileRepository;
import com.spring_ai.chat.Memory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AdminContextBuilder {

    private final UserRepository userRepository;
    private final AiRecommendationLogRepository logRepository;
    private final ProfileRepository profileRepository;

    public String buildContext() {
        long totalUsers    = userRepository.count();
        long blockedUsers  = userRepository.countByBlocked(true);
        long activeUsers   = totalUsers - blockedUsers;
        long totalRequests = logRepository.count();
        long successCount  = logRepository.countBySuccess(true);
        long failureCount  = logRepository.countBySuccess(false);
        long highRetry     = logRepository.countByAttemptCountGreaterThan(1);

        double successRate = totalRequests > 0 ? (successCount * 100.0 / totalRequests) : 0;
        double failureRate = totalRequests > 0 ? (failureCount * 100.0 / totalRequests) : 0;

        List<Object[]> topUsers = logRepository.findTopActiveUsers();
        StringBuilder topUsersText = new StringBuilder();
        for (Object[] row : topUsers) {
            topUsersText.append("  - ").append(row[0]).append(" (").append(row[1]).append(" requests)\n");
        }

        List<AiRecommendationLog> recentFailures = logRepository.findAll()
                .stream()
                .filter(log -> !log.isSuccess())
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(3)
                .toList();

        StringBuilder failuresText = new StringBuilder();
        recentFailures.forEach(log -> {
            // Truncate error response to 120 chars to avoid token overflow
            String errorSnippet = log.getResponse() != null
                    ? log.getResponse().replaceAll("\\s+", " ").trim()
                    : "unknown error";
            if (errorSnippet.length() > 120) errorSnippet = errorSnippet.substring(0, 120) + "...";
            failuresText
                    .append("  - User: ").append(log.getUsername())
                    .append(" | Attempts: ").append(log.getAttemptCount())
                    .append(" | Error: ").append(errorSnippet).append("\n");
        });

        long totalProfiles = profileRepository.count();

        return """
                System Statistics:
                - Total Users       : %d
                - Active Users      : %d
                - Blocked Users     : %d
                - Total Profiles    : %d
                - Total AI Requests : %d
                - Successful        : %d (%.1f%%)
                - Failed            : %d (%.1f%%)
                - High Retry (>1)   : %d

                Top Active Users:
                %s
                Recent Failed AI Requests:
                %s
                """.formatted(
                totalUsers, activeUsers, blockedUsers, totalProfiles,
                totalRequests, successCount, successRate,
                failureCount, failureRate, highRetry,
                topUsersText.isEmpty() ? "  None\n" : topUsersText,
                failuresText.isEmpty() ? "  None\n" : failuresText
        );
    }
}
