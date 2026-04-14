package com.spring_ai.chat.Memory.controller;

import com.spring_ai.chat.Memory.dto.FoodRecommendationDTO;
import com.spring_ai.chat.Memory.dto.response.ApiResponse;
import com.spring_ai.chat.Memory.entity.AiRecommendationLog;
import com.spring_ai.chat.Memory.service.impl.FoodRecommendationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/food")
public class FoodRecommendationController {

    private final FoodRecommendationService foodRecommendationService;

    @GetMapping("/recommend")
    public ResponseEntity<ApiResponse<FoodRecommendationDTO>> getRecommendation(@RequestHeader("Authorization") String bearerToken,
                                                                                HttpServletRequest request) {

        FoodRecommendationDTO data = foodRecommendationService.getRecommendation(bearerToken);

        return ResponseEntity.status(HttpStatus.OK)
                .body(
                        ApiResponse.success(data, "food recommendation generated successfully", request.getRequestURI())
                );
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<AiRecommendationLog>>> getHistory(@RequestHeader("Authorization") String bearerToken,
                                                                             HttpServletRequest request) {

        List<AiRecommendationLog> data = foodRecommendationService.getHistory(bearerToken);

        return ResponseEntity.status(HttpStatus.OK)
                .body(
                        ApiResponse.success(data, "history fetched successfully", request.getRequestURI())
                );
    }
}
