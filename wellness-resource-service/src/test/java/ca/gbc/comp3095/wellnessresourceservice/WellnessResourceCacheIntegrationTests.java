package ca.gbc.comp3095.wellnessresourceservice;

import ca.gbc.comp3095.wellnessresourceservice.config.RedisConfig;
import ca.gbc.comp3095.wellnessresourceservice.dto.WellnessResourceRequest;
import ca.gbc.comp3095.wellnessresourceservice.model.WellnessResource;
import ca.gbc.comp3095.wellnessresourceservice.repository.WellnessResourceRepository;
import ca.gbc.comp3095.wellnessresourceservice.service.WellnessResourceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;


import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test-redis") // application-test-redis.yml
@Testcontainers
@SpringBootTest
@Import(RedisConfig.class)
public class WellnessResourceCacheIntegrationTests {

    // PostgreSQL container
    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("t_wellness_resources")
            .withUsername("test")
            .withPassword("test");

    // Redis Testcontainer
    @Container
    static GenericContainer<?> redisContainer = new GenericContainer<>("redis:7.0.5")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        // DB properties
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);

        // Redis properties
        registry.add("spring.data.redis.host", redisContainer::getHost);
        registry.add("spring.data.redis.port", () -> redisContainer.getMappedPort(6379));
    }

    @Autowired
    private WellnessResourceService wellnessResourceService;

    @Autowired
    private WellnessResourceRepository repository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void cleanUp() {
        repository.deleteAll();

        // Clear all keys from Redis safely
        redisTemplate.keys("*").forEach(redisTemplate::delete);

        // Also clear Spring cache layers
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    @Test
    void shouldCacheAllResourcesAfterFetch() {
        wellnessResourceService.getAllWellnessResources(); // triggers caching

        // Use the correct key Spring uses for @Cacheable without parameters
        Object cached = redisTemplate.opsForValue().get("resourcesAll::" + SimpleKey.EMPTY);
        assertThat(cached).isNotNull();
        assertThat(((List<?>) cached).size()).isEqualTo(0); // empty initially
    }

    @Test
    void shouldCacheResourceById() {
        WellnessResourceRequest req = new WellnessResourceRequest(
                "Mindfulness 101", "Basics of mindfulness", "Mental Health", "http://example.com/mindfulness"
        );
        wellnessResourceService.createWellnessResource(req);
        WellnessResource resource = repository.findAll().get(0);

        // Fetch to cache
        wellnessResourceService.getResourceById(resource.getResourceId());

        // Retrieve cached entity
        Cache cache = cacheManager.getCache("resourceById");
        WellnessResource cached = cache.get(resource.getResourceId(), WellnessResource.class);

        assertThat(cached).isNotNull();
        assertThat(cached.getTitle()).isEqualTo("Mindfulness 101");
    }


    @Test
    void shouldEvictCacheOnDelete() {
        WellnessResourceRequest req = new WellnessResourceRequest(
                "Yoga Basics", "Intro to yoga", "Physical Health", "http://example.com/yoga"
        );
        wellnessResourceService.createWellnessResource(req);
        WellnessResource resource = repository.findAll().get(0);

        wellnessResourceService.getResourceById(resource.getResourceId());
        assertThat(redisTemplate.opsForValue().get("resourceById::" + resource.getResourceId())).isNotNull();

        wellnessResourceService.deleteWellnessResource(resource.getResourceId());
        assertThat(redisTemplate.opsForValue().get("resourceById::" + resource.getResourceId())).isNull();
    }


    @Test
    void shouldUpdateCacheOnUpdate() {

        WellnessResourceRequest req = new WellnessResourceRequest(
                "Sleep Tips", "Better rest guide", "Lifestyle", "http://example.com/sleep"
        );
        wellnessResourceService.createWellnessResource(req);
        WellnessResource resource = repository.findAll().get(0);

        // Trigger caching
        wellnessResourceService.getResourceById(resource.getResourceId());

        // Update resource (this returns a String and is cached)
        WellnessResourceRequest updatedReq = new WellnessResourceRequest(
                "Sleep Tips - Updated", "Updated info", "Lifestyle", "http://example.com/sleep"
        );
        wellnessResourceService.updateWellnessResource(resource.getResourceId(), updatedReq);

        // READ AS STRING (because that's what's cached)
        Cache cache = cacheManager.getCache("resourceById");
        String cached = cache.get(resource.getResourceId(), String.class);

        assertThat(cached).isNotNull();
        assertThat(cached).contains("Resource updated successfully");
    }

}
