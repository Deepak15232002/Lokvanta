
package com.lokvanta.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "Issue_Evidence")
public class IssueEvidence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "evidence_id")
    private Long evidenceId;

    // Connect evidence to its complaint
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false)
    private ReportIssue complaint;

    // Original uploaded file name
    @Column(name = "original_file_name")
    private String originalFileName;

    // File location on the server
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    // Example: image/jpeg or video/mp4
    @Column(name = "file_type", length = 100)
    private String fileType;

    @Column(name = "uploaded_date")
    private LocalDateTime uploadedDate;

    @PrePersist
    public void beforeSave() {
        if (uploadedDate == null) {
            uploadedDate = LocalDateTime.now();
        }
    }

    // Getters and Setters

    public Long getEvidenceId() {
        return evidenceId;
    }

    public void setEvidenceId(Long evidenceId) {
        this.evidenceId = evidenceId;
    }

    public ReportIssue getComplaint() {
        return complaint;
    }

    public void setComplaint(ReportIssue complaint) {
        this.complaint = complaint;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public LocalDateTime getUploadedDate() {
        return uploadedDate;
    }

    public void setUploadedDate(LocalDateTime uploadedDate) {
        this.uploadedDate = uploadedDate;
    }
}
