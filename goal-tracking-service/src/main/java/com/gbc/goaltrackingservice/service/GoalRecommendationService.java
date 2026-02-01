package com.gbc.goaltrackingservice.service;

import com.gbc.goaltrackingservice.client.WellnessResourceClient;
import com.gbc.goaltrackingservice.dto.WellnessResourceSummary;
import com.gbc.goaltrackingservice.model.Goal;
import com.gbc.goaltrackingservice.repository.GoalRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
public class GoalRecommendationService {

    private final GoalRepository goalRepository;
    private final WellnessResourceClient wellnessClient;
    private final RestTemplate restTemplate;

    @Value("${wellness.base-url}")
    private String wellnessBaseUrl;

    public GoalRecommendationService(GoalRepository goalRepository,
                                     WellnessResourceClient wellnessClient,
                                     RestTemplate restTemplate) {
        this.goalRepository = goalRepository;
        this.wellnessClient = wellnessClient;
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "wellnessResourceCB", fallbackMethod = "fallbackRecommendations")
    public List<WellnessResourceSummary> getRecommendations(String goalId) {

        // 1) Find the goal
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Goal not found: " + goalId));

        // 2) Use its category
        String category = goal.getCategory();
        log.info("Fetching wellness resources for goal {} with category '{}'", goalId, category);

        // 3) Call wellness client
        return wellnessClient.getResourcesByCategory(category);
    }

    // Fallback Method
    public List<WellnessResourceSummary> fallbackRecommendations(String goalId, Throwable ex) {
        log.error("Circuit Breaker triggered for wellness-service! goalId={}, cause={}",
                goalId, ex.toString());

        return List.of(
                new WellnessResourceSummary(
                        -1,
                        "Service Unavailable",
                        "N/A",
                        "Wellness resources are temporarily unavailable. Please try again later."
                )
        );
    }

}
