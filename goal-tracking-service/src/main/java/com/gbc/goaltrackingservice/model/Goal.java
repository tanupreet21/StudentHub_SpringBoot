package com.gbc.goaltrackingservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "goals")
public class Goal {

    @Id
    private String id;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @Pattern(regexp = "in-progress|completed", message = "Status must be 'in-progress' or 'completed'")
    private String status = "in-progress";

    private String category;

    public Goal() {}

    public Goal(String id, String title, String description, String status, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.category = category;
    }


    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
