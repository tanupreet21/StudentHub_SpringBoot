package ca.gbc.comp3095.eventservice.service;

import ca.gbc.comp3095.eventservice.dto.EventRequest;
import ca.gbc.comp3095.eventservice.dto.GoalCompletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoalCompletedEventListener {

    private final EventService eventService;

    @KafkaListener(
            topics = "${app.goal-completed-topic:goal-completed-events}",
            groupId = "event-service-group")
    public void handleGoalCompletedEvent(GoalCompletedEvent event) {
        log.info("Received GoalCompletedEvent from Kafka: goalId={}, title={}, category={}",
                event.getGoalId(), event.getTitle(), event.getCategory());

        EventRequest request = new EventRequest(
                "Suggested activity for: " + event.getTitle(),
                "Automatically suggested for completed goal in category: " + event.getCategory(),
                LocalDate.now().plusDays(1),
                "On Campus", 50);

        eventService.create(request);
    }
}
