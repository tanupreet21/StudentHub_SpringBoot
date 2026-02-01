package ca.gbc.comp3095.eventservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "events")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Event {

    @Id @GeneratedValue
    private Long id;

    private String title;
    private String description;

    private LocalDate date;
    private String location;
    private Integer capacity;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "event_registrations", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "student")
    @Builder.Default
    private Set<String> registeredStudents = new HashSet<>();

}
