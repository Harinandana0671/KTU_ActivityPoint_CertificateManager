package models;

import java.time.LocalDateTime;

public class CertificateType {
    private int certTypeId;
    private String certTypeName;
    private String description;
    private String templatePath;
    private boolean isActive;
    private LocalDateTime createdAt;

    // Default constructor
    public CertificateType() {}

    // Constructor
    public CertificateType(String certTypeName, String description) {
        this.certTypeName = certTypeName;
        this.description = description;
        this.isActive = true;
    }

    // Getters and Setters
    public int getCertTypeId() { return certTypeId; }
    public void setCertTypeId(int certTypeId) { this.certTypeId = certTypeId; }

    public String getCertTypeName() { return certTypeName; }
    public void setCertTypeName(String certTypeName) { this.certTypeName = certTypeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTemplatePath() { return templatePath; }
    public void setTemplatePath(String templatePath) { this.templatePath = templatePath; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { this.isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return certTypeName;
    }
}