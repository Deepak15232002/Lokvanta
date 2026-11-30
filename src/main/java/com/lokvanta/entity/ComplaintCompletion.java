
package com.lokvanta.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "Complaint_Completion")
public class ComplaintCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "completion_id")
    private Long completionId;

    @Column(name = "complaint_id", nullable = false)
    private Long complaintId;

    @Column(name = "contractor_email", nullable = false)
    private String contractorEmail;

    @Column(name = "completion_description",
            nullable = false, length = 2000)
    private String completionDescription;

    @Column(name = "submitted_date")
    private LocalDateTime submittedDate;

    @Column(name = "verification_status",
            nullable = false, length = 50)
    private String verificationStatus;

    @Column(name = "official_email")
    private String officialEmail;

    @Column(name = "official_remarks", length = 1000)
    private String officialRemarks;

    @Column(name = "verified_date")
    private LocalDateTime verifiedDate;

    @PrePersist
    public void beforeSave() {
        if (submittedDate == null) {
            submittedDate = LocalDateTime.now();
        }

        if (verificationStatus == null) {
            verificationStatus = "Awaiting Verification";
        }
    }

    public Long getCompletionId() {
        return completionId;
    }

    public void setCompletionId(Long completionId) {
        this.completionId = completionId;
    }

    public Long getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Long complaintId) {
        this.complaintId = complaintId;
    }

    public String getContractorEmail() {
        return contractorEmail;
    }

    public void setContractorEmail(String contractorEmail) {
        this.contractorEmail = contractorEmail;
    }

    public String getCompletionDescription() {
        return completionDescription;
    }

    public void setCompletionDescription(String completionDescription) {
        this.completionDescription = completionDescription;
    }

    public LocalDateTime getSubmittedDate() {
        return submittedDate;
    }

    public void setSubmittedDate(LocalDateTime submittedDate) {
        this.submittedDate = submittedDate;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public String getOfficialEmail() {
        return officialEmail;
    }

    public void setOfficialEmail(String officialEmail) {
        this.officialEmail = officialEmail;
    }

    public String getOfficialRemarks() {
        return officialRemarks;
    }

    public void setOfficialRemarks(String officialRemarks) {
        this.officialRemarks = officialRemarks;
    }

    public LocalDateTime getVerifiedDate() {
        return verifiedDate;
    }

    public void setVerifiedDate(LocalDateTime verifiedDate) {
        this.verifiedDate = verifiedDate;
    }
}
