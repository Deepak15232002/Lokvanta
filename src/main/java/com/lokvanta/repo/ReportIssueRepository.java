package com.lokvanta.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lokvanta.entity.ReportIssue;

public interface ReportIssueRepository extends JpaRepository<ReportIssue, Long> {

    List<ReportIssue> findByCitizenEmail(String citizenEmail);

    List<ReportIssue> findByStatus(String status);

    List<ReportIssue> findByOfficialEmail(String officialEmail);

    List<ReportIssue> findByCategory(String category);

    // Fetch complaints assigned to the selected contractor
    List<ReportIssue> findByAssignedContractorEmailIgnoreCaseOrderByComplaintDateDesc(String assignedContractorEmail);

    long count();

    long countByStatus(String status);
}