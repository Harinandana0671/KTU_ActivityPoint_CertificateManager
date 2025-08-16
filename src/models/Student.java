package models;

import java.time.LocalDateTime;

public class Student {
    private String studentId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private int semester;
    private String branch;
    private int admissionYear;
    private boolean isLateralEntry;
    private int totalActivityPoints;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor
    public Student() {}

    // Constructor with essential fields
    public Student(String studentId, String firstName, String lastName, 
                   String email, int semester, String branch, int admissionYear) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.semester = semester;
        this.branch = branch;
        this.admissionYear = admissionYear;
        this.totalActivityPoints = 0;
        this.isLateralEntry = false;
    }

    // Getters and Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return firstName + " " + lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public int getAdmissionYear() { return admissionYear; }
    public void setAdmissionYear(int admissionYear) { this.admissionYear = admissionYear; }

    public boolean isLateralEntry() { return isLateralEntry; }
    public void setLateralEntry(boolean lateralEntry) { this.isLateralEntry = lateralEntry; }

    public int getTotalActivityPoints() { return totalActivityPoints; }
    public void setTotalActivityPoints(int totalActivityPoints) { 
        this.totalActivityPoints = totalActivityPoints; 
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Utility methods
    public int getMinimumRequiredPoints() {
        return isLateralEntry ? 75 : 100;
    }

    public boolean hasCompletedActivityPoints() {
        return totalActivityPoints >= getMinimumRequiredPoints();
    }

    public int getRemainingPoints() {
        int remaining = getMinimumRequiredPoints() - totalActivityPoints;
        return remaining < 0 ? 0 : remaining;
    }

    @Override
    public String toString() {
        return studentId + " - " + getFullName() + " (" + branch + ")";
    }
}