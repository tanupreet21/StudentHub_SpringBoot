package ca.gbc.comp3095.eventservice;

import ca.gbc.comp3095.eventservice.dto.GoalCompletedEvent;
import ca.gbc.comp3095.eventservice.model.Event;
import ca.gbc.comp3095.eventservice.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;


@Testcontainers
@SpringBootTest
@EmbeddedKafka(
        partitions = 1,
        topics = {"goal-completed-events"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
public class GoalCompletedKafkaIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("eventdb")
                    .withUsername("admin")
                    .withPassword("password");

    @DynamicPropertySource
    static void configureProps(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");

        registry.add("resource.service.url", () -> "http://localhost:9090");

        registry.add("app.goal-completed-topic", () -> "goal-completed-events");
    }

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    private KafkaTemplate<String, GoalCompletedEvent> kafkaTemplate;

    @BeforeEach
    void setup() {

        eventRepository.deleteAll();

        Map<String, Object> configs =
                new HashMap<>(KafkaTestUtils.producerProps(embeddedKafkaBroker));
        var producerFactory = new DefaultKafkaProducerFactory<>(
                configs,
                new org.apache.kafka.common.serialization.StringSerializer(),
                new JsonSerializer<GoalCompletedEvent>()
        );
        kafkaTemplate = new KafkaTemplate<>(producerFactory);
    }

    @Test
    void whenGoalCompletedEventArrives_thenEventIsCreatedInDatabase() throws Exception {

        GoalCompletedEvent event = new GoalCompletedEvent(
                "goal-123",
                "Walk 30 minutes",
                "Physical"
        );

        kafkaTemplate.send("goal-completed-events", event.getGoalId(), event);
        kafkaTemplate.flush();

        Thread.sleep(2_000);

        List<Event> events = eventRepository.findAll();
        assertThat(events).isNotEmpty();

        Event saved = events.get(0);

        assertThat(saved.getTitle()).isEqualTo("Suggested activity for: " + event.getTitle());
        assertThat(saved.getDescription()).contains("completed goal");
        assertThat(saved.getLocation()).isNotBlank();
        assertThat(saved.getCapacity()).isGreaterThan(0);
    }


}
