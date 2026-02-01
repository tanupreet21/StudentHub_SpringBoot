package ca.gbc.comp3095.eventservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record EventRequest(
        @NotBlank String title,
        String description,
        @NotNull LocalDate date,
        @NotBlank String location,
        @NotNull @Positive Integer capacity

) {}
