package ca.gbc.comp3095.wellnessresourceservice.service;

import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceRequest;
import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceResponse;
import ca.gbc.comp3095.wellnessresourceservice.exception.ResourceNotFoundException;
import ca.gbc.comp3095.wellnessresourceservice.model.WellnessResource;
import ca.gbc.comp3095.wellnessresourceservice.repository.WellnessResourceRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class WellnessResourceServiceImpl implements WellnessResourceService {

    private final WellnessResourceRepository wellnessResourceRepository;

    // Create resource
    @Override
    @CacheEvict(value = "resourcesAll", allEntries = true) // Evict GET-all cache after creation
    public WellnessResourceResponse createWellnessResource(WellnessResourceRequest wellnessResourceRequest) {
        WellnessResource wellnessResource = new WellnessResource();
        wellnessResource.setTitle(wellnessResourceRequest.title());
        wellnessResource.setDescription(wellnessResourceRequest.description());
        wellnessResource.setCategory(wellnessResourceRequest.category());
        wellnessResource.setUrl(wellnessResourceRequest.url());

        WellnessResource saved = wellnessResourceRepository.save(wellnessResource);
        return mapToResponse(saved);

    }

    // Helper method to map entity to response DTO
    private WellnessResourceResponse mapToResponse(WellnessResource saved) {
        return new WellnessResourceResponse(
                saved.getResourceId(),
                saved.getTitle(),
                saved.getDescription(),
                saved.getCategory(),
                saved.getUrl()
        );
    }

    // Get all resources
    @Override
    @Cacheable(value = "resourcesAll")
    public List<WellnessResource> getAllWellnessResources() {
        return wellnessResourceRepository.findAll();
    }

    //Get resource by id
    @Override
    @Cacheable(value = "resourceById", key = "#id")
    public WellnessResource getResourceById(Integer id) {
        return wellnessResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
    }


    // Update resource
    @Override
    @CachePut(value = "resourceById", key = "#resourceId")
    @CacheEvict(value = "resourcesAll", allEntries = true) // Refresh GET-all cache
    public String updateWellnessResource(Integer resourceId, WellnessResourceRequest wellnessResourceRequest) {
        WellnessResource updated = wellnessResourceRepository.findById(resourceId).map(
                existing -> {
                    existing.setTitle(wellnessResourceRequest.title());
                    existing.setDescription(wellnessResourceRequest.description());
                    existing.setCategory(wellnessResourceRequest.category());
                    existing.setUrl(wellnessResourceRequest.url());
                    return wellnessResourceRepository.save(existing);
                })
                .orElseThrow(() -> new RuntimeException("Resource not found with id: " + resourceId));
        return "Resource updated successfully: " + updated.getResourceId();
    }

    // Delete resource
    @Override
    @CacheEvict(value = {"resourceById", "resourcesAll"}, allEntries = true)
    public void deleteWellnessResource(Integer resourceId) {
        if(! wellnessResourceRepository.existsById(resourceId)){
            throw new ResourceNotFoundException("Resource not found with id: " + resourceId);
        }
        wellnessResourceRepository.deleteById(resourceId);
    }

    // Filter by category
    @Override
    @Cacheable(value = "resourcesByCategory", key = "#category")
    public List<WellnessResource> findByCategoryIgnoreCase(String category) {
        return wellnessResourceRepository.findByCategoryIgnoreCase(category);
    }

    // Search by keyword
    @Override
    @Cacheable(value = "resourcesByKeyword", key = "#title")
    public List<WellnessResource> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description) {
        return wellnessResourceRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(title, description);
    }
}
