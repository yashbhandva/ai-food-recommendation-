package com.spring_ai.chat.Memory.prompt;

import org.springframework.stereotype.Component;

@Component
public class AdminPromptBuilder {

    public String buildPrompt(String systemContext, String adminQuery) {
        return """
                You are an AI System Monitor for a Health & Food Recommendation platform.

                STRICT RULES — YOU MUST FOLLOW EXACTLY:
                1. Return ONLY a single raw JSON object. No markdown, no ```json, no explanation, no text before or after.
                2. The response must start with { and end with } — nothing else.
                3. Do NOT add trailing commas. Do NOT add extra closing braces.
                4. Every string value must be in double quotes.
                5. Arrays must use square brackets []. Empty arrays are allowed: [].
                6. systemStatus must be exactly one of: "HEALTHY", "WARNING", "CRITICAL".
                7. Only use data from the system context below. Do NOT hallucinate.

                REQUIRED JSON STRUCTURE (copy this exactly, fill in values):
                {
                  "systemStatus": "HEALTHY",
                  "summary": "string",
                  "riskAlerts": [],
                  "actionableInsights": [],
                  "flaggedUsers": [],
                  "flaggedRecommendations": [],
                  "improvementSuggestions": [],
                  "analytics": {
                    "totalUsers": "string",
                    "activeUsers": "string",
                    "blockedUsers": "string",
                    "totalAiRequests": "string",
                    "successRate": "string",
                    "failureRate": "string",
                    "highRetryRequests": "string",
                    "topActiveUsers": [],
                    "popularDietTrends": []
                  }
                }

                SYSTEM DATA:
                %s

                ADMIN QUERY:
                %s
                """.formatted(systemContext, adminQuery);
    }
}
