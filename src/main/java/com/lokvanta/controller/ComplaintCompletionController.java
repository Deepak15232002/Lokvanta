
package com.lokvanta.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.lokvanta.entity.ComplaintCompletion;
import com.lokvanta.entity.ContractorUser;
import com.lokvanta.entity.ReportIssue;
import com.lokvanta.service.ComplaintCompletionService;
import com.lokvanta.service.ComplaintEvidenceService;
import com.lokvanta.service.ReportIssueService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/lokvanta/contractor")
public class ComplaintCompletionController {
    @Autowired
    private ComplaintCompletionService completionService;
    @Autowired
    private ComplaintEvidenceService evidenceService;
    @Autowired
    private ReportIssueService reportIssueService;
    // Folder where uploaded files will be stored
    private final Path uploadDirectory =Paths.get("uploads/completion-evidence").toAbsolutePath().normalize();

    // STEP 1: Open contractor completion form
    @GetMapping("/complete/{complaintId}")
    public String showCompletionForm(@PathVariable Long complaintId,HttpSession session,Model model) {

        ContractorUser contractor =(ContractorUser) session.getAttribute("contractor");

        if (contractor == null) {
            return "redirect:/lokvanta/login";
        }
        
        ReportIssue issue=reportIssueService.getComplaintById(complaintId);
        
        if(issue==null) {
        	 model.addAttribute("error", "Complaint not found.");
        	return "redirect:/lokvanta/contractor/complaints";
        }
        
        if(issue.getAssignedContractorEmail()==null||!issue.getAssignedContractorEmail().equalsIgnoreCase(contractor.getContractorEmail())) {
        	return "redirect:/lokvanta/contractor/complaints";
        }

        if(!"In Progress".equals(issue.getStatus())) {
        	return "redirect:/lokvanta/contractor/complaints";
        }
        
        model.addAttribute("complaintId", complaintId);

        return "contractor-completion-form";
    }

    @PostMapping("/submit-completion")
    public String submitCompletion(
            @RequestParam Long complaintId,
            @RequestParam String completionDescription,
            @RequestParam("evidenceFiles")
            List<MultipartFile> evidenceFiles,
            HttpSession session,
            Model model) {
        try {
            // STEP 1: Get logged-in contractor
            ContractorUser contractor =(ContractorUser) session.getAttribute("contractor");
            if (contractor == null) {
                return "redirect:/lokvanta/login";
            }
            // STEP 2: Find complaint
            ReportIssue issue =reportIssueService.getComplaintById(complaintId);

            if (issue == null) {
                return "redirect:/lokvanta/contractor/complaints";
            }
            // STEP 3: Check complaint belongs to this contractor
            if (issue.getAssignedContractorEmail() == null ||!issue.getAssignedContractorEmail().equalsIgnoreCase(contractor.getContractorEmail())) {
                return "redirect:/lokvanta/contractor/complaints";
            }
            // STEP 4: Check complaint status
            if (!"In Progress".equals(issue.getStatus())) {
                return "redirect:/lokvanta/contractor/complaints";
            }
            // STEP 5: Prevent duplicate submission
            List<ComplaintCompletion> previousCompletions =completionService.getByComplaintId(complaintId);
            boolean alreadySubmitted = previousCompletions.stream().anyMatch(c -> "Awaiting Verification".equals(c.getVerificationStatus()));
            if (alreadySubmitted) {
                model.addAttribute("error","You have already submitted this complaint for verification.");
                model.addAttribute("complaintId", complaintId);
                return "contractor-completion-form";
            }
            // STEP 6: Validate completion description
            if (completionDescription == null ||completionDescription.trim().isEmpty()) {
                model.addAttribute("error","Please enter completion description.");
                model.addAttribute("complaintId", complaintId);
                return "contractor-completion-form";
            }

            if (completionDescription.trim().length() > 2000) {
                model.addAttribute("error","Description cannot exceed 2000 characters.");
                model.addAttribute("complaintId", complaintId);
                return "contractor-completion-form";
            }
            // STEP 7: Validate evidence files
            if (evidenceFiles == null ||evidenceFiles.isEmpty() ||evidenceFiles.stream().allMatch(MultipartFile::isEmpty)) {
                model.addAttribute("error","Please upload at least one photo or video.");
                model.addAttribute("complaintId", complaintId);
                return "contractor-completion-form";
            }
            // Validate every file before saving the completion record
            for (MultipartFile file : evidenceFiles) {
                if (file.isEmpty()) {
                    continue;
                }
                String contentType = file.getContentType();

                if (contentType == null ||!(contentType.startsWith("image/") ||contentType.startsWith("video/"))) {
                    model.addAttribute("error","Only image and video files are allowed.");
                    model.addAttribute("complaintId", complaintId);
                    return "contractor-completion-form";
                }
            }
            // STEP 8: Create upload directory
            Files.createDirectories(uploadDirectory);
            // STEP 9: Create completion record
            ComplaintCompletion completion =new ComplaintCompletion();
            completion.setComplaintId(complaintId);
            completion.setContractorEmail(contractor.getContractorEmail());
            completion.setCompletionDescription(completionDescription.trim());
            completion.setVerificationStatus("Awaiting Verification");
            // Save in Complaint_Completion table
            ComplaintCompletion savedCompletion =completionService.saveCompletion(completion);
            // STEP 10: Save evidence files
            for (MultipartFile file : evidenceFiles) {
                if (file.isEmpty()) {
                    continue;
                }
                String contentType = file.getContentType();
                String originalName = file.getOriginalFilename();
                if (originalName == null || originalName.trim().isEmpty()) {
                    originalName = "evidence";
                }
                // Generate unique filename
                String extension = "";
                int dotIndex = originalName.lastIndexOf('.');
                if (dotIndex >= 0) {
                    extension = originalName.substring(dotIndex);
                }
                String storedName = UUID.randomUUID() + extension;

                Path destination =uploadDirectory.resolve(storedName).normalize();
                if (!destination.startsWith(uploadDirectory)) {
                    throw new IOException("Invalid file path");
                }
                // Copy file to upload folder
                Files.copy(file.getInputStream(), destination);
                // Save file details in Complaint_Evidence table
                evidenceService.saveEvidence(savedCompletion,originalName,
                        uploadDirectory.getFileName() + "/" + storedName,
                        contentType);
            }
            // STEP 11: Update Report_Issues status
            issue.setStatus("Awaiting Verification");
            issue.setStatusUpdatedAt(LocalDateTime.now());
            reportIssueService.updateComplaint(issue);
            // STEP 12: Show success page
            model.addAttribute("message","Completion submitted successfully. Awaiting official verification.");
            model.addAttribute("complaintId", complaintId);
            return "contractor-completion-success";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error","Unable to submit completion. Please try again.");
            model.addAttribute("complaintId", complaintId);
            return "contractor-completion-form";
        }
    }
}
