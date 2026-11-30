package com.lokvanta.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lokvanta.entity.ComplaintCompletion;
import com.lokvanta.entity.ComplaintEvidence;
import com.lokvanta.repo.ComplaintEvidenceRepo;

@Service
public class ComplaintEvidenceService {

    @Autowired
    private ComplaintEvidenceRepo evidenceRepo;

    // 1. Save evidence information
    public ComplaintEvidence saveEvidence(ComplaintCompletion completion,
            String fileName,
            String filePath,
            String fileType) {

        ComplaintEvidence evidence = new ComplaintEvidence();

        evidence.setCompletion(completion);
        evidence.setFileName(fileName);
        evidence.setFilePath(filePath);
        evidence.setFileType(fileType);
        evidence.setUploadedDate(LocalDateTime.now());

        return evidenceRepo.save(evidence);
    }

    // 2. Get all evidence for one completion
    public List<ComplaintEvidence> getEvidenceByCompletionId(Long completionId) {

        return evidenceRepo.findByCompletion_CompletionId(completionId);
    }

    // 3. Get all evidence records
    public List<ComplaintEvidence> getAllEvidence() {

        return evidenceRepo.findAll();
    }

    // 4. Find evidence using evidence ID
    public ComplaintEvidence getEvidenceById(Long evidenceId) {

        return evidenceRepo.findById(evidenceId).orElse(null);
    }
}