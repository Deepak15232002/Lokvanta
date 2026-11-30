
package com.lokvanta.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lokvanta.entity.ComplaintEvidence;

@Repository
public interface ComplaintEvidenceRepo extends JpaRepository<ComplaintEvidence, Long> {

    List<ComplaintEvidence> findByCompletion_CompletionId(Long completionId);
}
