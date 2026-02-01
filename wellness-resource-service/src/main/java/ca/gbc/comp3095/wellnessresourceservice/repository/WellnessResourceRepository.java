package ca.gbc.comp3095.wellnessresourceservice.repository;

import ca.gbc.comp3095.wellnessresourceservice.model.WellnessResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WellnessResourceRepository extends JpaRepository<WellnessResource, Integer> {

    // Find all resources if a given category(case insensitive)
    List<WellnessResource> findByCategoryIgnoreCase(String category);

    // Search by keyword in title or description(case insensitive)
    List<WellnessResource> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
}
