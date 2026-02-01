package ca.gbc.comp3095.eventservice.dto;

public record WellnessResourceSummary (
        Integer resourceId,
        String title,
        String category,
        String description
){
}
