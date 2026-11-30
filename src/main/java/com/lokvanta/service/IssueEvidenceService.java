package com.lokvanta.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lokvanta.entity.IssueEvidence;
import com.lokvanta.repo.IssueEvidenceRepository;

@Service
public class IssueEvidenceService {

    @Autowired
    private IssueEvidenceRepository repository;

    public IssueEvidence saveEvidence(IssueEvidence evidence) {
        return repository.save(evidence);
    }

    public List<IssueEvidence> getEvidenceByComplaintId(Long complaintId) {

        return repository.findByComplaint_ComplaintIdOrderByUploadedDateAsc(complaintId);
    }

    public List<IssueEvidence> getAllEvidence() {
        return repository.findAll();
    }
}