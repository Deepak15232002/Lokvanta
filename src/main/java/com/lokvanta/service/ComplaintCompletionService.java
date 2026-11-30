
package com.lokvanta.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lokvanta.entity.ComplaintCompletion;
import com.lokvanta.entity.ReportIssue;
import com.lokvanta.repo.ComplaintCompletionRepo;

@Service
public class ComplaintCompletionService {

    @Autowired
    private ComplaintCompletionRepo completionRepo;

    @Autowired
    private ReportIssueService reportIssueService;


    // 1. Save contractor completion details
    public ComplaintCompletion saveCompletion(
            ComplaintCompletion completion) {

        completion.setVerificationStatus("Awaiting Verification");

        completion.setSubmittedDate(LocalDateTime.now());

        return completionRepo.save(completion);
    }


    // 2. Get completion using complaint ID
    public List<ComplaintCompletion> getByComplaintId(
            Long complaintId) {

        return completionRepo.findByComplaintId(complaintId);
    }


    // 3. Get all completions submitted by contractor
    public List<ComplaintCompletion> getByContractorEmail(
            String contractorEmail) {

        return completionRepo.findByContractorEmail(contractorEmail);
    }


    // 4. Get all completions awaiting official verification
    public List<ComplaintCompletion> getPendingCompletions() {

        return completionRepo.findByVerificationStatus(
                "Awaiting Verification");
    }


    // 5. Get completion using completion ID
    public ComplaintCompletion getById(Long completionId) {

        return completionRepo.findById(completionId).orElse(null);
    }


    // 6. OFFICIAL APPROVES CONTRACTOR COMPLETION
    @Transactional
    public ComplaintCompletion approveCompletion(
            Long completionId,
            String officialName,
            String officialEmail,
            String remarks) {

        // Find contractor completion record
        ComplaintCompletion completion =completionRepo.findById(completionId).orElseThrow(() ->
                    new RuntimeException("Completion not found"));


        // Check whether completion is awaiting verification
        if (!"Awaiting Verification".equals(
                completion.getVerificationStatus())) {

            throw new IllegalStateException(
                    "Completion is not awaiting verification");
        }


        // Find original citizen complaint
        ReportIssue issue =
                reportIssueService.getComplaintById(
                        completion.getComplaintId());

        if (issue == null) {

            throw new RuntimeException("Complaint not found");
        }


        // Save official approval information
        completion.setVerificationStatus("Approved");

        completion.setOfficialEmail(officialEmail);

        completion.setOfficialRemarks(remarks);

        completion.setVerifiedDate(LocalDateTime.now());


        // Save updated completion record
        completionRepo.save(completion);


        // Update original complaint status
        issue.setStatus("Resolved");

        issue.setStatusUpdatedAt(LocalDateTime.now());

        reportIssueService.updateComplaint(issue);


        // Return approved completion
        return completion;
    }


    // 7. OFFICIAL REJECTS CONTRACTOR COMPLETION
    @Transactional
    public ComplaintCompletion rejectCompletion(
            long completionId,
            String officialEmail,
            String remarks) {

        // Find contractor completion record
        ComplaintCompletion completion =
                completionRepo.findById(completionId)
                .orElseThrow(() ->
                    new RuntimeException("Completion not found"));


        // Check verification status
        if (!"Awaiting Verification".equals(
                completion.getVerificationStatus())) {

            throw new IllegalStateException(
                    "Completion is not awaiting verification");
        }


        // Find original complaint
        ReportIssue issue =
                reportIssueService.getComplaintById(
                        completion.getComplaintId());

        if (issue == null) {

            throw new RuntimeException("Complaint not found");
        }


        // Save rejection information
        completion.setVerificationStatus("Rejected");

        completion.setOfficialEmail(officialEmail);

        completion.setOfficialRemarks(remarks);

        completion.setVerifiedDate(LocalDateTime.now());


        // Save rejected completion
        completionRepo.save(completion);


        // Return complaint to contractor
        issue.setStatus("In Progress");

        issue.setStatusUpdatedAt(LocalDateTime.now());

        reportIssueService.updateComplaint(issue);


        return completion;
    }

}
