package ca.gbc.comp3095.wellnessresourceservice;

import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceRequest;
import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceResponse;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import io.restassured.RestAssured;
import org.springframework.http.HttpStatus;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Integration tests for the Wellness Resource Service using Testcontainers and RestAssured.
 * This class spins up a temporary PostgreSQL container and tests all REST endpoints.
 */

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test") // ensures it loads application-test.yml
public class WellnessResourceServiceApplicationTests {

    /**
     * Starts a PostgreSQL test container for integration testing.
     * The database is automatically cleaned up after tests.
     */
    @Container
    static PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("t_wellness_resources")
            .withUsername("test")
            .withPassword("test");

    @LocalServerPort
    private int port;

    /**
     * Dynamically sets Spring Boot datasource properties to point to the Testcontainer database.
     */
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    /**
     * Sets the base URI and port for RestAssured before each test.
     */
    @BeforeEach
    void setup() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    /**
     * Helper method to create a WellnessResource via POST request.
     * Used in multiple tests for setup.
     */
    private WellnessResourceResponse createResource(String title, String description, String category, String url) {
        WellnessResourceRequest request = new WellnessResourceRequest(title, description, category, url);

        return given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/resource")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .as(WellnessResourceResponse.class);
    }


    /**
     * Test: Create a new resource and verify it can be retrieved successfully.
     */
    @Test
    void testCreateResource() {
        WellnessResourceResponse response = createResource(
                "Mindfulness",
                "Meditation for stress",
                "Mental Health",
                "https://example.com"
        );

        given()
                .when()
                .get("/api/resource/{resourceId}", response.resourceId())
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("title", equalTo("Mindfulness"))
                .body("category", equalTo("Mental Health"));
    }

    /**
     * Test: Update an existing resource and verify all updated fields.
     */
    @Test
    void testUpdateWellnessResource() {
        // Step 1: Create a resource
        WellnessResourceRequest createRequest = new WellnessResourceRequest(
                "Original Title",
                "Original Description",
                "Original Category",
                "https://example.com/original"
        );

        WellnessResourceResponse created = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .when()
                .post("/api/resource")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .as(WellnessResourceResponse.class);

        Integer resourceId = created.resourceId();

        // Step 2: Update the resource
        WellnessResourceRequest updateRequest = new WellnessResourceRequest(
                "Updated Title",
                "Updated Description",
                "Updated Category",
                "https://example.com/updated"
        );

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(updateRequest)
                .when()
                .put("/api/resource/{resourceId}", resourceId)
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        // Step 3: Verify the resource has been updated
        WellnessResourceResponse updated = RestAssured.given()
                .when()
                .get("/api/resource/{resourceId}", resourceId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .as(WellnessResourceResponse.class);

        // Assertions
        assertEquals("Updated Title", updated.title());
        assertEquals("Updated Description", updated.description());
        assertEquals("Updated Category", updated.category());
        assertEquals("https://example.com/updated", updated.url());
    }

    /**
     * Test: Delete an existing resource and confirm it's no longer retrievable.
     */
    @Test
    void testDeleteWellnessResource() {
        // Step 1: Create a resource
        WellnessResourceRequest createRequest = new WellnessResourceRequest(
                "To Be Deleted",
                "Delete this resource",
                "Temporary",
                "https://example.com/delete"
        );

        WellnessResourceResponse created = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .when()
                .post("/api/resource")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .as(WellnessResourceResponse.class);

        Integer resourceId = created.resourceId();

        // Step 2: Delete the resource
        RestAssured.given()
                .when()
                .delete("/api/resource/{resourceId}", resourceId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body(containsString("Resource deleted successfully"));

        // Step 3: Verify deletion returns 404
        RestAssured.given()
                .when()
                .get("/api/resource/{resourceId}", resourceId)
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(containsString("Resource not found with id"));
    }

    /**
     * Test: Retrieve all resources and verify that multiple entries are returned.
     */
    @Test
    void testGetAllResources() {
        createResource("Yoga", "Yoga class", "Fitness", "https://example.com/yoga");
        createResource("Meditation", "Meditation class", "Mental Health", "https://example.com/meditation");

        given()
                .when()
                .get("/api/resource")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("$", isA(List.class))
                .body("size()", greaterThanOrEqualTo(2));
    }

    /**
     * Test: Retrieve resources by category and ensure at least one result is returned.
     */
    @Test
    void testGetByCategory() {
        createResource("Resource A", "Description A", "CategoryTest", "https://example.com/a");

        given()
                .when()
                .get("/api/resource/category/{category}", "CategoryTest")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("$", hasSize(greaterThanOrEqualTo(1)));
    }

    /**
     * Test: Search resources by keyword in title or description.
     */
    @Test
    void testSearchByKeyword() {
        createResource("KeywordTest", "Description with keyword", "CategoryX", "https://example.com/kw");

        given()
                .queryParam("search", "KeywordTest")
                .when()
                .get("/api/resource/search")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("$", hasSize(greaterThanOrEqualTo(1)));
    }
}
