package ca.gbc.comp3095.eventservice.service.impl;

import ca.gbc.comp3095.eventservice.client.WellnessResourceClient;
import ca.gbc.comp3095.eventservice.dto.EventRequest;
import ca.gbc.comp3095.eventservice.dto.EventResponse;
import ca.gbc.comp3095.eventservice.dto.WellnessResourceSummary;
import ca.gbc.comp3095.eventservice.exception.ResourceNotFoundException;
import ca.gbc.comp3095.eventservice.model.Event;
import ca.gbc.comp3095.eventservice.repository.EventRepository;
import ca.gbc.comp3095.eventservice.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository repo;
    private final WellnessResourceClient wellnessClient;


    private String normalize(String s) {
        return (s == null) ? "" : s.trim().toLowerCase();
    }

    private EventResponse toDto(Event e) {
        return new EventResponse(
                e.getId(), e.getTitle(), e.getDescription(),
                e.getDate(), e.getLocation(), e.getCapacity(),
                e.getRegisteredStudents()
        );
    }

    @Override
    public List<EventResponse> getAll(String date, String location) {
        if (date != null && !date.isBlank()) {
            var d = LocalDate.parse(date);
            return repo.findByDate(d).stream().map(this::toDto).toList();
        }
        if (location != null && !location.isBlank()) {
            return repo.findByLocationIgnoreCase(location)
                    .stream().map(this::toDto).toList();
        }
        return repo.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public EventResponse getById(Long id) {
        var e = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event with id "+ id +" not found"));
        return toDto(e);
    }

    @Override
    public EventResponse create(EventRequest r) {
        Event e = Event.builder()
                .title(r.title()).description(r.description())
                .date(r.date()).location(r.location())
                .capacity(r.capacity())
                .build();
        return toDto(repo.save(e));
    }

    @Override
    public EventResponse update(Long id, EventRequest r) {
        Event e = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event with id "+ id +" not found"));
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setDate(r.date());
        e.setLocation(r.location());
        e.setCapacity(r.capacity());
        return toDto(repo.save(e));
    }

    @Override
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResourceNotFoundException("Event with id "+ id +" not found");
        }
        repo.deleteById(id);
    }


    @Override
    @Transactional
    public EventResponse register(Long id, String student) {
        Event e = repo.findById(id).orElseThrow();

        String target = normalize(student);


        boolean already = e.getRegisteredStudents().stream()
                .map(this::normalize)
                .anyMatch(s -> s.equals(target));

        if (already) {
            return toDto(e);
        }

        if (e.getRegisteredStudents().size() >= e.getCapacity()) {
            throw new IllegalStateException("Event is full");
        }

        e.getRegisteredStudents().add(student);
        return toDto(repo.save(e));
    }


    @Override
    @Transactional
    public EventResponse unregister(Long id, String student) {
        Event e = repo.findById(id).orElseThrow();

        String target = normalize(student);

        e.setRegisteredStudents(
                e.getRegisteredStudents().stream()
                        .filter(s -> !normalize(s).equals(target))
                        .collect(Collectors.toSet())
        );

        return toDto(repo.save(e));
    }

    @Override
    public List<WellnessResourceSummary> findResourcesByCategory(String category) {
        return wellnessClient.getResourcesByCategory(category);
    }
}
