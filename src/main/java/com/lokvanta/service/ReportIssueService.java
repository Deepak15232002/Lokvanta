
package com.lokvanta.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lokvanta.entity.ComplaintCompletion;
import com.lokvanta.entity.ComplaintEvidence;
import com.lokvanta.entity.IssueEvidence;
import com.lokvanta.entity.ReportIssue;
import com.lokvanta.repo.ComplaintCompletionRepo;
import com.lokvanta.repo.ComplaintEvidenceRepo;
import com.lokvanta.repo.IssueEvidenceRepository;
import com.lokvanta.repo.ReportIssueRepository;

@Service
public class ReportIssueService {

    private final ReportIssueRepository rir;

    @Autowired
    private IssueEvidenceRepository issueEvidenceRepo;

    @Autowired
    private ComplaintCompletionRepo completionRepo;

    @Autowired
    private ComplaintEvidenceRepo completionEvidenceRepo;
    
    public ReportIssueService(ReportIssueRepository rir) {
        this.rir = rir;
    }

    public ReportIssue saveComplaint(ReportIssue ri) {
        return rir.save(ri);
    }

    public List<ReportIssue> getAllComplaints() {
        return rir.findAll();
    }

    public List<ReportIssue> getComplaintByCategory(String category) {
        return rir.findByCategory(category);
    }

    public List<ReportIssue> getComplaintsByOfficialEmail(String email) {
        return rir.findByOfficialEmail(email);
    }

    public ReportIssue getComplaintById(Long id) {
        return rir.findById(id).orElse(null);
    }

    public List<ReportIssue> getComplaintsByCitizenEmail(String email) {
        return rir.findByCitizenEmail(email);
    }

    public ReportIssue updateComplaint(ReportIssue issue) {
        return rir.save(issue);
    }


@Transactional
public void deleteComplaint(Long id) {

    // STEP 1: Delete citizen evidence
    List<IssueEvidence> citizenEvidence =
            issueEvidenceRepo
            .findByComplaint_ComplaintIdOrderByUploadedDateAsc(id);

    issueEvidenceRepo.deleteAll(citizenEvidence);


    // STEP 2: Find contractor completion records
    List<ComplaintCompletion> completions =
            completionRepo.findByComplaintId(id);


    // STEP 3: Delete contractor evidence
    for (ComplaintCompletion completion : completions) {

        List<ComplaintEvidence> contractorEvidence =
                completionEvidenceRepo
                .findByCompletion_CompletionId(
                        completion.getCompletionId()
                );

        completionEvidenceRepo.deleteAll(contractorEvidence);
    }


    // STEP 4: Delete contractor completion records
    completionRepo.deleteAll(completions);


    // STEP 5: Delete main complaint
    rir.deleteById(id);
}


    public long getTotalComplaints() {
        return rir.count();
    }

    public long getPendingComplaints() {
        return rir.countByStatus("Pending");
    }

    public long getResolvedComplaints() {
        return rir.countByStatus("Resolved");
    }

    public long getInProgressComplaints() {
        return rir.countByStatus("In Progress");
    }

    // Assign complaint to one selected contractor
    @Transactional
    public boolean assignComplaint(
            Long complaintId,
            String contractorEmail,
            String contractorServiceCategory,
            String officialName,
            String officialEmail) {

        ReportIssue issue = rir.findById(complaintId).orElse(null);

        if (issue == null) {
            return false;
        }

        // Complaint must be Pending
        if (!"Pending".equalsIgnoreCase(issue.getStatus())) {
            return false;
        }

        // Verify contractor service category
        if (issue.getCategory() == null ||
                contractorServiceCategory == null ||
                !issue.getCategory().trim().equalsIgnoreCase(
                        contractorServiceCategory.trim())) {
            return false;
        }

        // Validate contractor email
        if (contractorEmail == null ||
                contractorEmail.trim().isEmpty()) {
            return false;
        }

        // Save selected contractor email
        issue.setAssignedContractorEmail(
                contractorEmail.trim().toLowerCase());

        // Save official details
        issue.setOfficialName(officialName);
        issue.setOfficialEmail(officialEmail);

        // Update complaint status
        issue.setStatus("In Progress");
        issue.setStatusUpdatedAt(LocalDateTime.now());

        rir.save(issue);

        return true;
    }

    // Retrieve complaints assigned to one contractor
    public List<ReportIssue> getComplaintsByContractorEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return List.of();
        }

        return rir.findByAssignedContractorEmailIgnoreCaseOrderByComplaintDateDesc(email.trim());
    }
}
