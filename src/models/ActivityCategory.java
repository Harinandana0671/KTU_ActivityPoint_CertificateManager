package models;

import java.time.LocalDateTime;

public class ActivityCategory {
    private int categoryId;
    private String categoryName;
    private String description;
    private int maxPoints;
    private LocalDateTime createdAt;

    // Default constructor
    public ActivityCategory() {}

    // Constructor
    public ActivityCategory(String categoryName, String description, int maxPoints) {
        this.categoryName = categoryName;
        this.description = description;
        this.maxPoints = maxPoints;
    }

    // Getters and Setters
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getMaxPoints() { return maxPoints; }
    public void setMaxPoints(int maxPoints) { this.maxPoints = maxPoints; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return categoryName;
    }
}