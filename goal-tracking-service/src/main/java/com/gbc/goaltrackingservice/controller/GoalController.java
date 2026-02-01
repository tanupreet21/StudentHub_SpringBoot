package com.gbc.goaltrackingservice.controller;

import com.gbc.goaltrackingservice.dto.GoalCompletedEvent;
import com.gbc.goaltrackingservice.dto.WellnessResourceSummary;
import com.gbc.goaltrackingservice.model.Goal;
import com.gbc.goaltrackingservice.repository.GoalRepository;
import com.gbc.goaltrackingservice.service.GoalRecommendationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;



@RestController
@RequestMapping("/goals")
public class GoalController {

    private final GoalRepository repository;
    private final GoalRecommendationService service;
    private final KafkaTemplate<String, GoalCompletedEvent> kafkaTemplate;
    private final String goalCompletedTopic;

    public GoalController(GoalRepository repository,
                          GoalRecommendationService service,
                          KafkaTemplate<String, GoalCompletedEvent> kafkaTemplate,
                          @Value("${app.goal-completed-topic}") String goalCompletedTopic) {
        this.repository = repository;
        this.service = service;
        this.kafkaTemplate = kafkaTemplate;
        this.goalCompletedTopic = goalCompletedTopic;
    }


    @GetMapping
    public List<Goal> getAllGoals() {
        return repository.findAll();
    }


    @GetMapping("/status/{status}")
    public List<Goal> getGoalsByStatus(@PathVariable String status) {
        return repository.findByStatus(status);
    }


    @GetMapping("/category/{category}")
    public List<Goal> getGoalsByCategory(@PathVariable String category) {
        return repository.findByCategory(category);
    }


    @PostMapping
    public ResponseEntity<Goal> createGoal(@RequestBody @Valid Goal goal) {
        Goal savedGoal = repository.save(goal);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedGoal);
    }


    @PatchMapping("/{id}/complete")
    public ResponseEntity<Goal> completeGoal(@PathVariable String id) {
        return repository.findById(id)
                .map(goal -> {
                    goal.setStatus("COMPLETED");
                    Goal saved = repository.save(goal);

                    GoalCompletedEvent event = new GoalCompletedEvent(
                            saved.getId(),
                            saved.getTitle(),
                            saved.getCategory()
                    );

                    kafkaTemplate.send(goalCompletedTopic, saved.getId(), event);

                    return ResponseEntity.ok(saved);
                 })

                .orElse(ResponseEntity.notFound().build());

    }


    @DeleteMapping("/{id}")
    public void deleteGoal(@PathVariable String id) {
        repository.deleteById(id);
    }

    //Endpoint for inter service communication with wellness resource service
    @GetMapping("/{goalId}/recommendations")
    public List<WellnessResourceSummary> getResources(@PathVariable("goalId")String goalId){
        return service.getRecommendations(goalId);
    }
}
