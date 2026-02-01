package ca.gbc.comp3095.eventservice;

import ca.gbc.comp3095.eventservice.model.Event;
import ca.gbc.comp3095.eventservice.repository.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@EmbeddedKafka(
        partitions = 1,
        topics = {"goal-completed-events"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class EventServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres")
            .withDatabaseName("eventdb")
            .withUsername("admin")
            .withPassword("password");


    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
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

    @BeforeEach
    void clean() {
        eventRepository.deleteAll();
    }


    private Event newEvent(String title) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription("Desc for " + title);
        e.setLocation("Room 210");
        e.setCapacity(30);
        e.setDate(LocalDate.now());
        return e;
    }


    @Test
    void testSaveAndFindEvent() {
        Event event = new Event();
        event.setTitle("Yoga Workshop");
        event.setDescription("This is yoga workshop");
        event.setLocation("Room 210");
        event.setCapacity(30);
        event.setDate(LocalDate.now());

        eventRepository.save(event);

        List<Event> all = eventRepository.findAll();
        assertFalse(all.isEmpty());
        assertEquals("Yoga Workshop", all.get(0).getTitle());
    }

    @Test
    void testSaveAnd(){
        eventRepository.save(newEvent("A"));
        eventRepository.save(newEvent("B"));

        long count = eventRepository.count();
        assertEquals(2L, count);
    }

    @Test
    void testFindAllEvent() {
        eventRepository.save(newEvent("Yoga"));
        eventRepository.save(newEvent("Meditation"));

        List<Event> all = eventRepository.findAll();
        assertEquals(2, all.size());
        assertTrue(all.stream().anyMatch(e -> e.getTitle().equals("Yoga")));
        assertTrue(all.stream().anyMatch(e -> e.getTitle().equals("Meditation")));
    }

    @Test
    void testFindEventById() {
        Event saved = eventRepository.save(newEvent("FindMe"));

        Optional<Event> found = eventRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("FindMe", found.get().getTitle());
    }

    @Test
    void testUpdateEvent() {
        Event saved = eventRepository.save(newEvent("Before Update"));

        saved.setTitle("After Update");
        saved.setCapacity(45);
        Event updated = eventRepository.save(saved);

        Optional<Event> fetched = eventRepository.findById(updated.getId());
        assertTrue(fetched.isPresent());
        assertEquals("After Update", fetched.get().getTitle());
        assertEquals(45, fetched.get().getCapacity());
    }

    @Test
    void testDeleteEvent() {
        Event saved = eventRepository.save(newEvent("To Delete"));

        eventRepository.deleteById(saved.getId());

        Optional<Event> missing = eventRepository.findById(saved.getId());
        assertTrue(missing.isEmpty());
        assertEquals(0, eventRepository.findAll().size());
    }
}
