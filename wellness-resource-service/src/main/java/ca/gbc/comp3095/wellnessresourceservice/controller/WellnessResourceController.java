package ca.gbc.comp3095.wellnessresourceservice.controller;

import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceRequest;
import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceResponse;
import ca.gbc.comp3095.wellnessresourceservice.exception.ResourceNotFoundException;
import ca.gbc.comp3095.wellnessresourceservice.model.WellnessResource;
import ca.gbc.comp3095.wellnessresourceservice.service.WellnessResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resource")
@RequiredArgsConstructor
public class WellnessResourceController {

    private final WellnessResourceService wellnessResourceService;

    //Create a new resource
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<WellnessResourceResponse> createWellnessResource(@RequestBody WellnessResourceRequest wellnessResourceRequest) {
        WellnessResourceResponse wellnessResourceResponse = wellnessResourceService.createWellnessResource(wellnessResourceRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(wellnessResourceResponse);
    }

    //Get all resources
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<WellnessResource> getAllWellnessResources() {
        return wellnessResourceService.getAllWellnessResources();
    }


    // Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<WellnessResource> getWellnessResourceById(@PathVariable("id") Integer id) {
        WellnessResource resource = wellnessResourceService.getResourceById(id);
        return ResponseEntity.ok(resource);
    }


    // Update resource
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateWellnessResource(@PathVariable("id") Integer id,
                                                       @RequestBody WellnessResourceRequest wellnessResourceRequest) {
        wellnessResourceService.updateWellnessResource(id, wellnessResourceRequest);
        return ResponseEntity.noContent().build(); // 204
    }

    // Delete resource
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteWellnessResourceById(@PathVariable("id") Integer id) {
        wellnessResourceService.deleteWellnessResource(id);
        return ResponseEntity.ok("Resource deleted successfully: " + id);
    }

    //Filter resources by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<WellnessResource>> getByCategory(@PathVariable("category") String category) {
        List<WellnessResource> resources = wellnessResourceService.findByCategoryIgnoreCase(category);
        return ResponseEntity.ok(resources);
    }

    //Search resources by keyword in title or description
    @GetMapping("/search")
    public ResponseEntity<List<WellnessResource>> searchByKeyword(@RequestParam String search) {
        List<WellnessResource> resources = wellnessResourceService.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(search, search);
        return ResponseEntity.ok(resources);
    }

}
