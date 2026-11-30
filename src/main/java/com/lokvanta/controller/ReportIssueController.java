
package com.lokvanta.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.lokvanta.entity.CitizenUser;
import com.lokvanta.entity.IssueEvidence;
import com.lokvanta.entity.ReportIssue;
import com.lokvanta.service.IssueEvidenceService;
import com.lokvanta.service.ReportIssueService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/lokvanta")
public class ReportIssueController {

    @Autowired
    private ReportIssueService ris;

    @Autowired
    private IssueEvidenceService issueEvidenceService;

    private final Path uploadDir =
            Paths.get("uploads", "issue-evidence")
                    .toAbsolutePath()
                    .normalize();


    // Open Report Issue Page
    @GetMapping("/reportIssue")
    public String reportIssue(
            HttpSession session,
            RedirectAttributes ra,
            Model m) {

        CitizenUser citizen =
                (CitizenUser) session.getAttribute("citizen");

        if (citizen == null) {

            session.setAttribute("fromReportIssue", true);

            session.setAttribute(
                    "redirectAfterLogin",
                    "/lokvanta/reportIssue"
            );

            ra.addFlashAttribute(
                    "message",
                    "Please Login As Citizen To Report An Issue."
            );

            return "redirect:/lokvanta/login";
        }

        m.addAttribute("issue", new ReportIssue());

        return "report-issue";
    }


    // Save Complaint with Multiple Evidence Files
    @PostMapping("/saveComplaint")
    public String saveComplaint(
            @Valid
            @ModelAttribute("issue") ReportIssue issue,
            BindingResult result,
            @RequestParam(
                    value = "evidenceFiles",
                    required = false
            )
            List<MultipartFile> files,
            HttpSession session,
            RedirectAttributes ra) {
        CitizenUser citizen =(CitizenUser) session.getAttribute("citizen");
        // Check citizen login
        if (citizen == null) {
            return "redirect:/lokvanta/login";
        }

        // Validate complaint fields
        if (result.hasErrors()) {
            return "report-issue";
        }
        try {
            // Set citizen email
            issue.setCitizenEmail(citizen.getEmail());
            // STEP 1: Prepare and validate all uploaded files
            List<MultipartFile> validFiles = new ArrayList<>();
            List<String> newFileNames = new ArrayList<>();
            if (files != null) {
                for (MultipartFile file : files) {
                    if (file == null || file.isEmpty()) {
                        continue;
                    }
                    String originalName = file.getOriginalFilename();
                    if (originalName == null ||!originalName.contains(".")) {
                        ra.addFlashAttribute("error","Invalid evidence filename.");
                        return "redirect:/lokvanta/reportIssue";
                    }
                    // Get extension
                    String extension = originalName.substring(
                            originalName.lastIndexOf(".") + 1
                    ).toLowerCase();
                    // Get content type
                    String contentType = file.getContentType();
                    // Validate image and video formats
                    boolean validImage =
                            ("jpg".equals(extension) ||
                             "jpeg".equals(extension)) &&
                             "image/jpeg".equalsIgnoreCase(contentType)
                            ||
                            "png".equals(extension) &&
                            "image/png".equalsIgnoreCase(contentType)
                            ||
                            "gif".equals(extension) &&
                            "image/gif".equalsIgnoreCase(contentType);

                    boolean validVideo =
                            "mp4".equals(extension) &&
                            "video/mp4".equalsIgnoreCase(contentType)
                            ||
                            "webm".equals(extension) &&
                            "video/webm".equalsIgnoreCase(contentType);

                    if (!validImage && !validVideo) {
                        ra.addFlashAttribute(
                                "error",
                                "Only JPG, JPEG, PNG, GIF, MP4 and WEBM files are allowed."
                        );

                        return "redirect:/lokvanta/reportIssue";
                    }

                    // Maximum 50 MB per file
                    if (file.getSize() > 50L * 1024 * 1024) {

                        ra.addFlashAttribute(
                                "error",
                                "Each evidence file must be below 50 MB."
                        );

                        return "redirect:/lokvanta/reportIssue";
                    }

                    // Generate unique filename
                    String newFileName =
                            UUID.randomUUID().toString()
                            + "."
                            + extension;

                    validFiles.add(file);

                    newFileNames.add(newFileName);
                }
            }


            // STEP 2: Create upload directory
            Files.createDirectories(uploadDir);


            // STEP 3: Preserve first image path for old pages
            // The old evidenceFile field is not used for the new
            // multiple-evidence relationship.

            for (int i = 0; i < validFiles.size(); i++) {

                String contentType =validFiles.get(i).getContentType();

                if (contentType != null &&contentType.startsWith("image/")) {

                    issue.setEvidenceFile("/issue-evidence/" + newFileNames.get(i));

                    break;
                }
            }


            // STEP 4: Save complaint first
            // This generates the complaint ID.

            ReportIssue savedIssue =ris.saveComplaint(issue);


            // STEP 5: Save every file and its database record

            for (int i = 0; i < validFiles.size(); i++) {

                MultipartFile file = validFiles.get(i);

                String newFileName = newFileNames.get(i);

                Path destination =
                        uploadDir.resolve(newFileName).normalize();

                if (!destination.startsWith(uploadDir)) {
                    throw new IOException("Invalid file path.");
                }

                // Save physical file
                file.transferTo(destination.toFile());


                // Create evidence entity
                IssueEvidence evidence = new IssueEvidence();

                // Connect to the saved complaint
                evidence.setComplaint(savedIssue);

                // Original filename
                evidence.setOriginalFileName(
                        file.getOriginalFilename()
                );

                // Physical file location
                evidence.setFilePath(
                        "/issue-evidence/" + newFileName
                );

                // Image or video content type
                evidence.setFileType(
                        file.getContentType()
                );

                // Save evidence record in Issue_Evidence table
                issueEvidenceService.saveEvidence(evidence);
            }


            // STEP 6: Success message

            System.out.println(
                    "Complaint ID: " + savedIssue.getComplaintId()
            );

            System.out.println(
                    "Total Evidence Files: " + validFiles.size()
            );

            ra.addFlashAttribute(
                    "success",
                    "Complaint Submitted Successfully."
            );

            return "redirect:/lokvanta/myComplaints";

        } catch (IOException e) {

            e.printStackTrace();

            ra.addFlashAttribute(
                    "error",
                    "Evidence upload failed. Please try again."
            );

            return "redirect:/lokvanta/reportIssue";
        }
    }


    // View My Complaints
 // View My Complaints
    @GetMapping("/myComplaints")
    public String myComplaints(HttpSession session, Model m) {

        CitizenUser citizen = (CitizenUser) session.getAttribute("citizen");

        if (citizen == null) {
            return "redirect:/lokvanta/login";
        }

        List<ReportIssue> complaints =
                ris.getComplaintsByCitizenEmail(citizen.getEmail());

        Map<Long, List<IssueEvidence>> evidenceByComplaint = new HashMap<>();

        for (ReportIssue complaint : complaints) {

            List<IssueEvidence> evidenceList =
                    issueEvidenceService.getEvidenceByComplaintId(
                            complaint.getComplaintId()
                    );

            evidenceByComplaint.put(
                    complaint.getComplaintId(),
                    evidenceList
            );
        }

        m.addAttribute("complaints", complaints);
        m.addAttribute("evidenceByComplaint", evidenceByComplaint);

        return "my-complaints";
    }


    // Edit Complaint
    @GetMapping("/editComplaint/{id}")
    public String editComplaint(
            @PathVariable Long id,
            Model model,
            HttpSession session) {

        CitizenUser citizen =
                (CitizenUser) session.getAttribute("citizen");

        if (citizen == null) {
            return "redirect:/lokvanta/login";
        }

        ReportIssue complaint = ris.getComplaintById(id);

        model.addAttribute("issue", complaint);

        return "edit-complaint";
    }


    // Update Complaint
    @PostMapping("/updateComplaint")
    public String updateComplaint(
            @ModelAttribute("issue") ReportIssue issue,
            RedirectAttributes ra) {

        ris.updateComplaint(issue);

        ra.addFlashAttribute(
                "success",
                "Complaint Updated Successfully"
        );

        return "redirect:/lokvanta/myComplaints";
    }


    // Delete Complaint
    @GetMapping("/deleteComplaint/{id}")
    public String deleteComplaint(
            @PathVariable Long id,
            RedirectAttributes ra) {

        ris.deleteComplaint(id);

        ra.addFlashAttribute(
                "success",
                "Complaint Deleted Successfully"
        );

        return "redirect:/lokvanta/myComplaints";
    }

}
	