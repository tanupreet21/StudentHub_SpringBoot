package ca.gbc.comp3095.eventservice.controller;

import ca.gbc.comp3095.eventservice.dto.WellnessResourceSummary;
import ca.gbc.comp3095.eventservice.dto.EventRequest;
import ca.gbc.comp3095.eventservice.dto.EventResponse;
import ca.gbc.comp3095.eventservice.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService service;
    private final RestTemplate restTemplate;


    @Value("${resource.service.url}")
    private String resourceServiceUrl;






    @GetMapping
    public List<EventResponse> getAll(@RequestParam(required = false) String date,
                                   @RequestParam(required = false) String location) {
        return service.getAll(date, location);
    }

    @GetMapping("/{id}")
    public EventResponse getById(@PathVariable Long id) {

        return service.getById(id);

    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(@Valid @RequestBody EventRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {

        service.delete(id);
    }

    @PostMapping("/{id}/register")
    public EventResponse register(@PathVariable Long id, @RequestParam String student) {
        return service.register(id, student);
    }

    @PostMapping("/{id}/unregister")
    public EventResponse unregister(@PathVariable Long id, @RequestParam String student) {
        return service.unregister(id, student);
    }

    @GetMapping("/resources")
    public List<WellnessResourceSummary> getResorces(@RequestParam String category){
        return service.findResourcesByCategory(category);
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello, from event-service";
    }

    @GetMapping("/resources-test")
    public String testResourceService() {

        String url = resourceServiceUrl + "/api/resource";

        return restTemplate.getForObject(url, String.class);

    }

}
