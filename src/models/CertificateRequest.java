package models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CertificateRequest {
    private int requestId;
    private String studentId;
    private int certTypeId;
    private LocalDate requestDate;
    private String purpose;
    private String status; // pending, processing, completed, rejected
    private String processedBy;
    private LocalDateTime processedDate;
    private String certificateNumber;
    private String filePath;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Additional fields for display
    private String studentName;
    private String certTypeName;

    // Default constructor
    public CertificateRequest() {}

    // Constructor
    public CertificateRequest(String studentId, int certTypeId, LocalDate requestDate, String purpose) {
        this.studentId = studentId;
        this.certTypeId = certTypeId;
        this.requestDate = requestDate;
        this.purpose = purpose;
        this.status = "pending";
    }

    // Getters and Setters
    public int getRequestId() { return requestId; }
    public void setRequestId(int requestId) { this.requestId = requestId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public int getCertTypeId() { return certTypeId; }
    public void setCertTypeId(int certTypeId) { this.certTypeId = certTypeId; }

    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getProcessedBy() { return processedBy; }
    public void setProcessedBy(String processedBy) { this.processedBy = processedBy; }

    public LocalDateTime getProcessedDate() { return processedDate; }
    public void setProcessedDate(LocalDateTime processedDate) { this.processedDate = processedDate; }

    public String getCertificateNumber() { return certificateNumber; }
    public void setCertificateNumber(String certificateNumber) { this.certificateNumber = certificateNumber; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Display fields
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCertTypeName() { return certTypeName; }
    public void setCertTypeName(String certTypeName) { this.certTypeName = certTypeName; }

    // Utility methods
    public boolean isPending() { return "pending".equals(status); }
    public boolean isProcessing() { return "processing".equals(status); }
    public boolean isCompleted() { return "completed".equals(status); }
    public boolean isRejected() { return "rejected".equals(status); }

    @Override
    public String toString() {
        return requestId + " - " + studentId + " (" + certTypeName + ")";
    }
}