package ca.gbc.comp3095.eventservice.dto;

public class GoalCompletedEvent {

    private String goalId;
    private String title;
    private String category;

    public GoalCompletedEvent() {}

    public GoalCompletedEvent(String goalId, String title, String category) {
        this.goalId = goalId;
        this.title = title;
        this.category = category;
    }

    public String getGoalId() {
        return goalId;
    }

    public void setGoalId(String goalId) {
        this.goalId = goalId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
