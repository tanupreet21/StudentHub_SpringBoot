package ca.gbc.comp3095.eventservice.service;

import ca.gbc.comp3095.eventservice.dto.WellnessResourceSummary;
import ca.gbc.comp3095.eventservice.dto.EventResponse;
import ca.gbc.comp3095.eventservice.dto.EventRequest;

import java.util.List;

public interface EventService {
    List<EventResponse> getAll(String date, String location);
    EventResponse create(EventRequest request);
    EventResponse update(Long id, EventRequest request);
    EventResponse getById(Long id);
    void delete(Long id);
    EventResponse register(Long id, String student);
    EventResponse unregister(Long id, String student);

    List<WellnessResourceSummary> findResourcesByCategory(String category);
}
