package com.spring_ai.chat.Memory.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring_ai.chat.Memory.dto.FoodRecommendationDTO;
import com.spring_ai.chat.Memory.dto.MealDTO;
import com.spring_ai.chat.Memory.entity.AiRecommendationLog;
import com.spring_ai.chat.Memory.entity.UserProfile;
import com.spring_ai.chat.Memory.exception.ResourceNotFoundException;
import com.spring_ai.chat.Memory.prompt.FoodRecommendationPromptBuilder;
import com.spring_ai.chat.Memory.repository.AiRecommendationLogRepository;
import com.spring_ai.chat.Memory.repository.ProfileRepository;
import com.spring_ai.chat.Memory.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FoodRecommendationService {

    private static final int MAX_RETRIES = 3;
    private static final int HISTORY_LIMIT = 2;

    private final ChatClient.Builder chatClientBuilder;
    private final FoodRecommendationPromptBuilder promptBuilder;
    private final ProfileRepository profileRepository;
    private final JwtUtils jwtUtils;
    private final AiRecommendationLogRepository logRepository;
    private final ChatMemory chatMemory;
    private final ObjectMapper objectMapper;

    public List<AiRecommendationLog> getHistory(String bearerToken) {
        String token = bearerToken.startsWith("Bearer ") ? bearerToken.substring(7) : bearerToken;
        String username = jwtUtils.getUsernameFromToken(token);
        return logRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    public FoodRecommendationDTO getRecommendation(String bearerToken) {

        String token = bearerToken.startsWith("Bearer ") ? bearerToken.substring(7) : bearerToken;
        String username = jwtUtils.getUsernameFromToken(token);

        UserProfile profile = profileRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found! Please create your profile first."));

        List<String> previousMeals = extractPreviousMealNames(username);
        String prompt = promptBuilder.buildPrompt(profile, previousMeals);

        FoodRecommendationDTO response = null;
        Exception lastException = null;
        int attempt = 0;

        while (attempt < MAX_RETRIES) {
            attempt++;
            try {
                log.info("AI call attempt {}/{} for user: {}", attempt, MAX_RETRIES, username);

                response = chatClientBuilder.build()
                        .prompt()
                        .advisors(MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(username)
                                .build())
                        .user(prompt)
                        .call()
                        .entity(FoodRecommendationDTO.class);

                validate(response);
                break;

            } catch (Exception e) {
                lastException = e;
                log.warn("AI attempt {}/{} failed for user {}: {}", attempt, MAX_RETRIES, username, e.getMessage());
                // Don't retry on token limit errors — it will never succeed
                if (isTokenLimitError(e)) break;
            }
        }

        saveLog(username, prompt, response, lastException, attempt);

        if (response == null) {
            if (isTokenLimitError(lastException)) {
                throw new RuntimeException("AI request failed: your meal history is too large. Please contact support or wait for history to be trimmed.");
            }
            throw new RuntimeException("Failed to generate food recommendation after " + MAX_RETRIES + " attempts");
        }

        return response;
    }

    private List<String> extractPreviousMealNames(String username) {
        List<String> mealNames = new ArrayList<>();
        try {
            List<String> recentResponses = logRepository.findRecentSuccessfulResponses(username, HISTORY_LIMIT);
            for (String json : recentResponses) {
                FoodRecommendationDTO dto = objectMapper.readValue(json, FoodRecommendationDTO.class);
                if (dto.getBreakfast() != null) mealNames.add(dto.getBreakfast().getName());
                if (dto.getLunch() != null)     mealNames.add(dto.getLunch().getName());
                if (dto.getDinner() != null)    mealNames.add(dto.getDinner().getName());
            }
        } catch (Exception e) {
            log.warn("Could not parse previous meal history for user {}: {}", username, e.getMessage());
        }
        return mealNames;
    }

    private void saveLog(String username, String prompt, FoodRecommendationDTO response, Exception lastException, int attempt) {
        try {
            String responseText;
            if (response != null) {
                responseText = objectMapper.writeValueAsString(response);
            } else if (isTokenLimitError(lastException)) {
                responseText = "Token limit exceeded: meal history too large for AI model.";
            } else {
                responseText = lastException != null ? lastException.getMessage() : "Unknown error";
                // Truncate raw error to avoid bloating DB with Groq HTML/JSON error bodies
                if (responseText != null && responseText.length() > 300) {
                    responseText = responseText.substring(0, 300) + "...";
                }
            }
            logRepository.save(AiRecommendationLog.builder()
                    .username(username)
                    .prompt(prompt)
                    .response(responseText)
                    .success(response != null)
                    .attemptCount(attempt)
                    .build());
        } catch (Exception e) {
            log.error("Failed to save AI recommendation log", e);
        }
    }

    private boolean isTokenLimitError(Throwable e) {
        Throwable current = e;
        while (current != null) {
            String msg = current.getMessage() != null ? current.getMessage() : "";
            if (msg.contains("rate_limit_exceeded") || msg.contains("tokens per minute")
                    || msg.contains("Request too large") || msg.contains("413")
                    || msg.contains("token limit")) {
                return true;
            }
            if (current instanceof HttpClientErrorException httpEx) {
                String body = httpEx.getResponseBodyAsString();
                if (body.contains("rate_limit_exceeded") || body.contains("tokens per minute")
                        || body.contains("Request too large")) {
                    return true;
                }
            }
            current = current.getCause();
        }
        return false;
    }

    private void validate(FoodRecommendationDTO dto) {
        if (dto == null ||
                dto.getBreakfast() == null ||
                dto.getLunch() == null ||
                dto.getDinner() == null ||
                dto.getSnacks() == null ||
                dto.getHealthSummary() == null ||
                dto.getFoodsToAvoid() == null ||
                dto.getLifestyleTips() == null) {
            throw new RuntimeException("Invalid AI response structure");
        }
        validateMeal(dto.getBreakfast());
        validateMeal(dto.getLunch());
        validateMeal(dto.getDinner());
        validateMeal(dto.getSnacks());
    }

    private void validateMeal(MealDTO meal) {
        if (meal.getCalories() <= 0 || meal.getProtein() < 0) {
            throw new RuntimeException("Invalid meal data from AI");
        }
    }
}
