package com.gbc.goaltrackingservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.boot.test.web.client.TestRestTemplate;



import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GoalApiIT {

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

    @DynamicPropertySource
    static void mongoProps(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);

        registry.add("app.goal-completed-topic", () -> "goal-completed-events");
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
    }

    @Test
    @DisplayName("POST /goals → Creates a goal and retrieves it using GET /goals")
    void createAndGetGoals() {
        var payload = Map.of(
                "title", "Exercise",
                "description", "Daily walking",
                "category", "HEALTH",
                "status", "in-progress"
        );

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        var req = new HttpEntity<>(payload, headers);

        var createResp = rest.postForEntity(baseUrl + "/goals", req, String.class);
        assertThat(createResp.getStatusCode()).isIn(HttpStatus.CREATED, HttpStatus.OK);

        var listResp = rest.getForEntity(baseUrl + "/goals", String.class);



        assertThat(listResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResp.getBody()).contains("Exercise");
    }
}
