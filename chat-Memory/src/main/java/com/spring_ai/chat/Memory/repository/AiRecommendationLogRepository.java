package com.spring_ai.chat.Memory.repository;

import com.spring_ai.chat.Memory.entity.AiRecommendationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiRecommendationLogRepository extends JpaRepository<AiRecommendationLog, Long> {
    List<AiRecommendationLog> findByUsernameOrderByCreatedAtDesc(String username);

    @Query(value = """
            SELECT response FROM ai_recommendation_log
            WHERE username = :username AND success = true
            ORDER BY created_at DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<String> findRecentSuccessfulResponses(@Param("username") String username, @Param("limit") int limit);

    long countBySuccess(boolean success);

    long countByAttemptCountGreaterThan(int attempts);

    @Query(value = """
            SELECT username, COUNT(*) as total
            FROM ai_recommendation_log
            GROUP BY username
            ORDER BY total DESC
            LIMIT 5
            """, nativeQuery = true)
    List<Object[]> findTopActiveUsers();
}
