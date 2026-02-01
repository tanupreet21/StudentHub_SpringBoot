package com.gbc.goaltrackingservice.repository;

import com.gbc.goaltrackingservice.model.Goal;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface GoalRepository extends MongoRepository<Goal, String> {
    List<Goal> findByStatus(String status);
    List<Goal> findByCategory(String category);
}

