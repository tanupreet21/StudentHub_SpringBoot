package com.gbc.goaltrackingservice.dto;

public record WellnessResourceSummary (
        Integer resourceId,
        String title,
        String category,
        String description
){
}
