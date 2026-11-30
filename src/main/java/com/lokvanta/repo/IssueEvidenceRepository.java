
package com.lokvanta.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lokvanta.entity.IssueEvidence;

@Repository
public interface IssueEvidenceRepository extends JpaRepository<IssueEvidence, Long> {

    List<IssueEvidence>findByComplaint_ComplaintIdOrderByUploadedDateAsc(Long complaintId);
}
