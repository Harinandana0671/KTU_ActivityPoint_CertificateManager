package models;

public class Activity {
    private int activityId;
    private int categoryId;
    private String activityName;
    private int level1Points;
    private int level2Points;
    private int level3Points;
    private int level4Points;
    private int level5Points;
    private int minDurationDays;
    private String evidenceRequired;
    private String categoryName; // For display purposes

    // Default constructor
    public Activity() {}

    // Constructor
    public Activity(int categoryId, String activityName, int level1Points, 
                    int level2Points, int level3Points, int level4Points, 
                    int level5Points, String evidenceRequired) {
        this.categoryId = categoryId;
        this.activityName = activityName;
        this.level1Points = level1Points;
        this.level2Points = level2Points;
        this.level3Points = level3Points;
        this.level4Points = level4Points;
        this.level5Points = level5Points;
        this.evidenceRequired = evidenceRequired;
    }

    // Getters and Setters
    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    public int getLevel1Points() { return level1Points; }
    public void setLevel1Points(int level1Points) { this.level1Points = level1Points; }

    public int getLevel2Points() { return level2Points; }
    public void setLevel2Points(int level2Points) { this.level2Points = level2Points; }

    public int getLevel3Points() { return level3Points; }
    public void setLevel3Points(int level3Points) { this.level3Points = level3Points; }

    public int getLevel4Points() { return level4Points; }
    public void setLevel4Points(int level4Points) { this.level4Points = level4Points; }

    public int getLevel5Points() { return level5Points; }
    public void setLevel5Points(int level5Points) { this.level5Points = level5Points; }

    public int getMinDurationDays() { return minDurationDays; }
    public void setMinDurationDays(int minDurationDays) { this.minDurationDays = minDurationDays; }

    public String getEvidenceRequired() { return evidenceRequired; }
    public void setEvidenceRequired(String evidenceRequired) { this.evidenceRequired = evidenceRequired; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    // Utility method to get points for specific level
    public int getPointsForLevel(int level) {
        switch (level) {
            case 1: return level1Points;
            case 2: return level2Points;
            case 3: return level3Points;
            case 4: return level4Points;
            case 5: return level5Points;
            default: return 0;
        }
    }

    public String getLevelDescription(int level) {
        switch (level) {
            case 1: return "College Level";
            case 2: return "Zonal Level";
            case 3: return "State/University Level";
            case 4: return "National Level";
            case 5: return "International Level";
            default: return "Unknown Level";
        }
    }

    @Override
    public String toString() {
        return activityName + " (" + categoryName + ")";
    }
}