package ca.gbc.comp3095.eventservice.dto;


import java.time.LocalDate;
import java.util.Set;

public record EventResponse(
        Long id,
        String title,
        String description,
        LocalDate date,
        String location,
        Integer capacity,
        Set<String> registeredStudents
) {
}
