package com.spring_ai.chat.Memory.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminAiResponseDTO {

    private String systemStatus;
    private String summary;
    private List<String> riskAlerts;
    private List<String> actionableInsights;
    private List<String> flaggedUsers;
    private List<String> flaggedRecommendations;
    private List<String> improvementSuggestions;
    private AnalyticsDTO analytics;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AnalyticsDTO {
        private String totalUsers;
        private String activeUsers;
        private String blockedUsers;
        private String totalAiRequests;
        private String successRate;
        private String failureRate;
        private String highRetryRequests;
        private List<String> topActiveUsers;
        private List<String> popularDietTrends;
    }
}
