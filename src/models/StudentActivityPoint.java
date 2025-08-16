package models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentActivityPoint {
    private int recordId;
    private String studentId;
    private int activityId;
    private int achievementLevel;
    private int pointsAwarded;
    private LocalDate activityDate;
    private int semester;
    private String academicYear;
    private String evidenceDocument;
    private String status; // pending, verified, rejected
    private String verifiedBy;
    private LocalDateTime verifiedDate;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Additional fields for display
    private String studentName;
    private String activityName;
    private String categoryName;

    // Default constructor
    public StudentActivityPoint() {}

    // Constructor
    public StudentActivityPoint(String studentId, int activityId, int achievementLevel,
                                int pointsAwarded, LocalDate activityDate, int semester,
                                String academicYear, String evidenceDocument) {
        this.studentId = studentId;
        this.activityId = activityId;
        this.achievementLevel = achievementLevel;
        this.pointsAwarded = pointsAwarded;
        this.activityDate = activityDate;
        this.semester = semester;
        this.academicYear = academicYear;
        this.evidenceDocument = evidenceDocument;
        this.status = "pending";
    }

    // Getters and Setters
    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public int getActivityId() { return activityId; }
    public void setActivityId(int activityId) { this.activityId = activityId; }

    public int getAchievementLevel() { return achievementLevel; }
    public void setAchievementLevel(int achievementLevel) { this.achievementLevel = achievementLevel; }

    public int getPointsAwarded() { return pointsAwarded; }
    public void setPointsAwarded(int pointsAwarded) { this.pointsAwarded = pointsAwarded; }

    public LocalDate getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDate activityDate) { this.activityDate = activityDate; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public String getEvidenceDocument() { return evidenceDocument; }
    public void setEvidenceDocument(String evidenceDocument) { this.evidenceDocument = evidenceDocument; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public LocalDateTime getVerifiedDate() { return verifiedDate; }
    public void setVerifiedDate(LocalDateTime verifiedDate) { this.verifiedDate = verifiedDate; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Display fields
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getActivityName() { return activityName; }
    public void setActivityName(String activityName) { this.activityName = activityName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getLevelDescription() {
        switch (achievementLevel) {
            case 1: return "College Level";
            case 2: return "Zonal Level";
            case 3: return "State/University Level";
            case 4: return "National Level";
            case 5: return "International Level";
            default: return "Unknown Level";
        }
    }

    public boolean isPending() { return "pending".equals(status); }
    public boolean isVerified() { return "verified".equals(status); }
    public boolean isRejected() { return "rejected".equals(status); }

    @Override
    public String toString() {
        return studentId + " - " + activityName + " (" + pointsAwarded + " points)";
    }
}