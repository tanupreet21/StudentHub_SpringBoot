package ca.gbc.comp3095.eventservice.client;

import ca.gbc.comp3095.eventservice.dto.WellnessResourceSummary;
import ca.gbc.comp3095.eventservice.exception.ExternalServiceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WellnessResourceClient {

    private final RestTemplate restTemplate;
    @Value("${resource.service.url}")
    private String resourceServiceUrl;

    @CircuitBreaker(name = "wellnessResourceService", fallbackMethod = "fallbackResources")
    public List<WellnessResourceSummary> getResourcesByCategory(String category) {

            String url = resourceServiceUrl + "/api/resource/category/" + category;
            ResponseEntity<WellnessResourceSummary[]> response =
                    restTemplate.getForEntity(url, WellnessResourceSummary[].class);

            return Arrays.asList(response.getBody());
    }

    // FALLBACK METHOD
    public List<WellnessResourceSummary> fallbackResources(String category, Throwable ex) {

        System.out.println("CIRCUIT BREAKER TRIGGERED: wellness-resource-service is DOWN");

        return List.of(new WellnessResourceSummary(
                -1,
                "Service Unavailable",
                category,
                "Wellness resources are temporarily unavailable. Please try again later."
        ));
    }
}
