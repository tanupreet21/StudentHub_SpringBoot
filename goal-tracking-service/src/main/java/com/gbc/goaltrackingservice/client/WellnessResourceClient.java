package com.gbc.goaltrackingservice.client;

import com.gbc.goaltrackingservice.dto.WellnessResourceSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WellnessResourceClient {

    private final RestTemplate restTemplate;

    @Value("${wellness.base-url}")
    private String resourceServiceUrl;

    public List<WellnessResourceSummary> getResourcesByCategory(String category) {

        String url = resourceServiceUrl + "/api/resource/category/" + category;

        ResponseEntity<WellnessResourceSummary[]> response =
                restTemplate.getForEntity(url, WellnessResourceSummary[].class);

        return Arrays.asList(response.getBody());
    }

}
