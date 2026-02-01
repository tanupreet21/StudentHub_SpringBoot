package ca.gbc.comp3095.wellnessresourceservice.service;

import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceRequest;
import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceResponse;
import ca.gbc.comp3095.wellnessresourceservice.exception.ResourceNotFoundException;
import ca.gbc.comp3095.wellnessresourceservice.model.WellnessResource;

import java.util.List;
import java.util.Optional;

public interface WellnessResourceService {

    WellnessResourceResponse createWellnessResource(WellnessResourceRequest wellnessResourceRequest);
    List<WellnessResource> getAllWellnessResources();
    WellnessResource getResourceById(Integer id) throws ResourceNotFoundException;
    String updateWellnessResource(Integer resourceId, WellnessResourceRequest wellnessResourceRequest);
    void deleteWellnessResource(Integer resourceId);
    List<WellnessResource> findByCategoryIgnoreCase(String category);
    List<WellnessResource> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
}
