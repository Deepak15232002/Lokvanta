
package com.lokvanta.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lokvanta.entity.ComplaintCompletion;

@Repository
public interface ComplaintCompletionRepo 	extends JpaRepository<ComplaintCompletion, Long> {

    List<ComplaintCompletion> findByComplaintId(Long complaintId);

    List<ComplaintCompletion> findByContractorEmail(String contractorEmail);

    List<ComplaintCompletion> findByVerificationStatus(String status);
}
