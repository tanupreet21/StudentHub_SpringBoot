package ca.gbc.comp3095.wellnessresourceservice.dto;

public record WellnessResourceResponse(
        Integer resourceId,
        String title,
        String description,
        String category,
        String url
) {
}
