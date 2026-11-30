
package com.lokvanta.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.lokvanta.entity.ComplaintCompletion;
import com.lokvanta.entity.ComplaintEvidence;
import com.lokvanta.entity.ContractorUser;
import com.lokvanta.entity.IssueEvidence;
import com.lokvanta.entity.OfficialUser;
import com.lokvanta.entity.ReportIssue;
import com.lokvanta.service.ComplaintCompletionService;
import com.lokvanta.service.ComplaintEvidenceService;
import com.lokvanta.service.ContractorService;
import com.lokvanta.service.IssueEvidenceService;
import com.lokvanta.service.OfficialService;
import com.lokvanta.service.ReportIssueService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/lokvanta")
public class OfficialController {

    @Autowired
    private OfficialService officialService;

    @Autowired
    private ReportIssueService ris;

    @Autowired
    private ContractorService contractorService;

    @Autowired
    private ComplaintCompletionService completionService;

    @Autowired
    private ComplaintEvidenceService evidenceService;

    @Autowired
    private PasswordEncoder pe;
    @Autowired
    private IssueEvidenceService issueEvidenceService;

    @PostMapping("/official_register")
    public String registerOfficial(
            @RequestParam("officialName") String name,
            @RequestParam("department") String department,
            @RequestParam("employeeId") String employeeId,
            @RequestParam("officialEmail") String email,
            @RequestParam("officialPassword") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            Model m,
            HttpSession session) {

        if (name == null || name.trim().length() < 3) {
            m.addAttribute("officialError","Name must contain at least 3 characters");
            return "register";
        }

        if (department == null || department.trim().isEmpty()) {
            m.addAttribute("officialError","Department is required");
            return "register";
        }

        if (employeeId == null || employeeId.trim().isEmpty()) {
            m.addAttribute("officialError","Employee ID is required");
            return "register";
        }

        employeeId = employeeId.trim();

        if (officialService.employeeIdExists(employeeId)) {
            m.addAttribute("officialError","Employee ID is already registered");
            return "register";
        }

        if (email == null || email.trim().isEmpty()) {
            m.addAttribute("officialError","Email is required");
            return "register";
        }

        email = email.trim().toLowerCase();

        if (officialService.emailExists(email)) {
            m.addAttribute("officialError","Email is already registered");
            return "register";
        }

        if (password == null || password.trim().isEmpty()) {
            m.addAttribute("officialError","Password is required");
            return "register";
        }

        if (confirmPassword == null ||!password.equals(confirmPassword)) {

            m.addAttribute("officialError","Passwords do not match");
            return "register";
        }

        if (password.length() < 8) {
            m.addAttribute("officialError","Password must contain at least 8 characters");
            return "register";
        }

        OfficialUser official = new OfficialUser();

        official.setOfficialName(name.trim());
        official.setDepartment(department.trim());
        official.setEmployeeId(employeeId);
        official.setOfficialEmail(email);
        official.setPassword(password);

        try {

            OfficialUser savedOfficial =officialService.saveOfficial(official);

            session.setAttribute("loggedIn", true);
            session.setAttribute("official", savedOfficial);

            return "success";

        } catch (org.springframework.dao.DataIntegrityViolationException ex) {

            ex.printStackTrace();

            m.addAttribute("officialError","Registration failed. Please check your details.");

            return "register";
        }
    }


   

    @PostMapping("/official_login")
    public String loginOfficial(
            @RequestParam("officialEmail") String email,
            @RequestParam("employeeId") String employeeId,
            @RequestParam("officialPassword") String password,
            Model model,
            HttpSession session) {

        OfficialUser official = officialService.getOfficialByEmail(email.trim().toLowerCase());

        if (official == null) {
            model.addAttribute("officialLoginError","Email is not registered");
            return "login";
        }

        if (!official.getEmployeeId().equals(employeeId.trim())) {
            model.addAttribute("officialLoginError","Invalid Employee ID");
            return "login";
        }

        if (!pe.matches(password, official.getPassword())) {
            model.addAttribute("officialLoginError","Invalid password");
            return "login";
        }

        session.setAttribute("loggedIn", true);
        session.setAttribute("official", official);

        session.removeAttribute("citizen");
        session.removeAttribute("contractor");

        return "dashboard";
    }




    @GetMapping("/official/complaints")
    public String officialComplaints(
            HttpSession session,
            Model model) {

        // Step 1: Get the logged-in official
        OfficialUser official =(OfficialUser) session.getAttribute("official");
        // Step 2: Check whether the official is logged in
        if (official == null ||!Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
            return "redirect:/lokvanta/login";
        }
        // Step 3: Get the official's department
        String department = official.getDepartment().trim();
        // Step 4: Get complaints belonging to the official's department
        List<ReportIssue> complaints =new ArrayList<>(ris.getComplaintByCategory(department));
        // Step 5: Also get complaints under Other category
        List<ReportIssue> otherComplaints =ris.getComplaintByCategory("Other");
        complaints.addAll(otherComplaints);
        // Step 6: Generate complaint numbers
        int number = 1;
        for (ReportIssue complaint : complaints) {
            complaint.setOfficialComplaintNumber(number++);
        }
        // Step 7: Load citizen-uploaded evidence
        Map<Long, List<IssueEvidence>> evidenceByComplaint =new HashMap<>();

        for (ReportIssue complaint : complaints) {
            List<IssueEvidence> evidenceList =issueEvidenceService.getEvidenceByComplaintId(complaint.getComplaintId());
            evidenceByComplaint.put(complaint.getComplaintId(),evidenceList != null ? evidenceList : new ArrayList<>());
        }
        // Step 8: Load contractor completion evidence
        Map<Long, List<ComplaintEvidence>> completionEvidenceByComplaint =new HashMap<>();
        // Step 9: Store completion IDs awaiting verification
        Map<Long, Long> pendingCompletionIds = new HashMap<>();

        for (ReportIssue complaint : complaints) {
            List<ComplaintEvidence> contractorEvidenceList =new ArrayList<>();
            // Check whether this complaint is assigned to this official
            boolean assignedToThisOfficial =
                    complaint.getOfficialEmail() != null &&
                    complaint.getOfficialEmail().equalsIgnoreCase(
                            official.getOfficialEmail());

            // If another official owns this complaint,
            // do not load its contractor evidence
            if (!assignedToThisOfficial) {
                completionEvidenceByComplaint.put(complaint.getComplaintId(),contractorEvidenceList);
                continue;
            }

            // Get completion records for this complaint
            List<ComplaintCompletion> completions =completionService.getByComplaintId(complaint.getComplaintId());
            if (completions != null) {
                for (ComplaintCompletion completion : completions) {
                    // Load contractor-uploaded photos and videos
                    List<ComplaintEvidence> savedEvidence =evidenceService.getEvidenceByCompletionId(completion.getCompletionId());
                    if (savedEvidence != null) {
                        contractorEvidenceList.addAll(savedEvidence);
                    }
                    // Store completion ID only when verification is pending
                    if ("Awaiting Verification".equals(completion.getVerificationStatus()) &&"Awaiting Verification".equals(complaint.getStatus())) {
                        pendingCompletionIds.put(complaint.getComplaintId(),completion.getCompletionId());
                    }
                }
            }

            // Store contractor evidence for this complaint
            completionEvidenceByComplaint.put(complaint.getComplaintId(),contractorEvidenceList);
        }

        // Step 10: Send complaint details to HTML
        model.addAttribute("complaints",complaints);

        // Step 11: Send citizen evidence
        model.addAttribute("evidenceByComplaint",evidenceByComplaint);

        // Step 12: Send contractor completion evidence
        model.addAttribute("completionEvidenceByComplaint",completionEvidenceByComplaint);

        // Step 13: Send official details
        model.addAttribute("officialName",official.getOfficialName());

        model.addAttribute("officialEmail",official.getOfficialEmail());

        model.addAttribute("department",department);

        // Step 14: Send pending completion IDs
        model.addAttribute("pendingCompletionIds",pendingCompletionIds);

        // Step 15: Open official complaints page
        return "official-complaints";
    }

    private boolean canOfficialHandleComplaint(
            OfficialUser official,
            ReportIssue complaint) {

        if (official.getDepartment() == null ||complaint.getCategory() == null) {
            return false;
        }

        String department = official.getDepartment().trim();
        String category = complaint.getCategory().trim();

        return department.equalsIgnoreCase(category) || "Other".equalsIgnoreCase(category);
    }


  

    @GetMapping("/official/accept/{id}")
    public String showAvailableContractors(
            @PathVariable("id") Long id,
            HttpSession session,
            Model model) {

        OfficialUser official =(OfficialUser) session.getAttribute("official");
        if (official == null ||!Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
            return "redirect:/lokvanta/login";
        }

        ReportIssue complaint = ris.getComplaintById(id);

        if (complaint == null ||!canOfficialHandleComplaint(official, complaint) ||!"Pending".equals(complaint.getStatus())) {
            return "redirect:/lokvanta/official/complaints";
        }

        List<ContractorUser> contractors =contractorService.getContractorsByCategory(complaint.getCategory());

        model.addAttribute("complaint", complaint);
        model.addAttribute("contractors", contractors);

        return "assign-contractor";
    }


    

    @PostMapping("/official/assign/{id}")
    public String assignContractor(
            @PathVariable("id") Long complaintId,
            @RequestParam("contractorEmail") String contractorEmail,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        OfficialUser official =(OfficialUser) session.getAttribute("official");
        if (official == null ||!Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
            return "redirect:/lokvanta/login";
        }
        ReportIssue complaint =ris.getComplaintById(complaintId);
        if (complaint == null ||!canOfficialHandleComplaint(official, complaint)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid complaint.");
            return "redirect:/lokvanta/official/complaints";
        }

        if (!"Pending".equalsIgnoreCase(complaint.getStatus())) {
            redirectAttributes.addFlashAttribute("errorMessage","This complaint is already assigned or processed.");
            return "redirect:/lokvanta/official/complaints";
        }

        ContractorUser contractor =contractorService.getContractorByEmail(contractorEmail.trim().toLowerCase());
        if (contractor == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Contractor not found.");
            return "redirect:/lokvanta/official/accept/"+ complaintId;
        }

        if (contractor.getServiceCategory() == null ||
                !complaint.getCategory().trim().equalsIgnoreCase(
                        contractor.getServiceCategory().trim())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Contractor service does not match complaint category.");

            return "redirect:/lokvanta/official/accept/"
                    + complaintId;
        }

        boolean assigned = ris.assignComplaint(
                complaintId,
                contractor.getContractorEmail(),
                contractor.getServiceCategory(),
                official.getOfficialName(),
                official.getOfficialEmail());

        if (assigned) {

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Complaint successfully assigned to "
                            + contractor.getContractorName()
                            + ". Status changed to In Progress.");

        } else {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Assignment failed. Please refresh and try again.");
        }

        return "redirect:/lokvanta/official/complaints";
    }


    

    @GetMapping("/official/contractor-response/{completionId}")
    public String viewContractorResponse(
            @PathVariable("completionId") Long completionId,
            HttpSession session,
            Model model) {

        // 1. Check whether the official is logged in
        OfficialUser official =
                (OfficialUser) session.getAttribute("official");

        if (official == null ||
                !Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {

            return "redirect:/lokvanta/login";
        }

        // 2. Get contractor completion details
        ComplaintCompletion completion =
                completionService.getById(completionId);

        if (completion == null ||!"Awaiting Verification".equals(completion.getVerificationStatus())) {

            return "redirect:/lokvanta/official/complaints";
        }

        // 3. Get the original citizen complaint
        ReportIssue complaint =ris.getComplaintById(completion.getComplaintId());

        if (complaint == null ||complaint.getOfficialEmail() == null ||!complaint.getOfficialEmail().equalsIgnoreCase(
                        official.getOfficialEmail())) {

            return "redirect:/lokvanta/official/complaints";
        }

        // 4. Get citizen's original photos and videos
        List<IssueEvidence> citizenEvidenceList =issueEvidenceService.getEvidenceByComplaintId(complaint.getComplaintId());

        // 5. Get contractor's completion photos and videos
        List<ComplaintEvidence> evidenceList =evidenceService.getEvidenceByCompletionId(completionId);

        // 6. Send all details to the HTML page
        model.addAttribute("complaint", complaint);

        model.addAttribute("completion", completion);

        model.addAttribute("citizenEvidenceList",citizenEvidenceList);

        model.addAttribute("evidenceList",evidenceList);

        return "official-contractor-response";
    }



@PostMapping("/official/approve-completion/{completionId}")
public String approveCompletion(
        @PathVariable("completionId") Long completionId,
        @RequestParam(value = "remarks", required = false)
                String remarks,
        HttpSession session,
        RedirectAttributes redirectAttributes) {

    OfficialUser official =
            (OfficialUser) session.getAttribute("official");

    if (official == null ||
            !Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {

        return "redirect:/lokvanta/login";
    }

    ComplaintCompletion completion =
            completionService.getById(completionId);

    if (completion == null ||
            !"Awaiting Verification".equals(
                    completion.getVerificationStatus())) {

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Completion is not available for approval.");

        return "redirect:/lokvanta/official/complaints";
    }

    ReportIssue complaint =
            ris.getComplaintById(completion.getComplaintId());

    if (complaint == null ||
            complaint.getOfficialEmail() == null ||
            !complaint.getOfficialEmail().equalsIgnoreCase(
                    official.getOfficialEmail())) {

        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "You are not authorized to approve this complaint.");

        return "redirect:/lokvanta/official/complaints";
    }

    // Save official name, email, remarks and verification date.
    // Also update the original complaint status to Resolved.
    completionService.approveCompletion(
            completionId,
            official.getOfficialName(),
            official.getOfficialEmail(),
            remarks == null ? "" : remarks.trim()
    );

    redirectAttributes.addFlashAttribute(
            "successMessage",
            "Contractor completion approved. Complaint marked Resolved.");

    return "redirect:/lokvanta/official/complaints";
}


   

    @PostMapping("/official/reject-completion/{completionId}")
    public String rejectCompletion(
            @PathVariable("completionId") Long completionId,
            @RequestParam("remarks") String remarks,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        OfficialUser official =
                (OfficialUser) session.getAttribute("official");

        if (official == null ||
                !Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {

            return "redirect:/lokvanta/login";
        }

        if (remarks == null || remarks.trim().isEmpty()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please provide a reason for rejecting the completion.");

            return "redirect:/lokvanta/official/complaints";
        }

        ComplaintCompletion completion =
                completionService.getById(completionId);

        if (completion == null ||
                !List.of(
                        "Awaiting Verification",
                        "Approved",
                        "Rejected"
                ).contains(completion.getVerificationStatus())) {

            return "redirect:/lokvanta/official/complaints";
        }

        ReportIssue complaint =
                ris.getComplaintById(completion.getComplaintId());

        if (complaint == null ||
                complaint.getOfficialEmail() == null ||
                !complaint.getOfficialEmail().equalsIgnoreCase(
                        official.getOfficialEmail())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You are not authorized to reject this complaint.");

            return "redirect:/lokvanta/official/complaints";
        }

        completionService.rejectCompletion(
                completionId,
                official.getOfficialEmail(),
                remarks.trim());

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Completion rejected. Contractor can submit the work again.");

        return "redirect:/lokvanta/official/complaints";
    }


    

    @GetMapping("/official/evidence/{evidenceId}")
    public ResponseEntity<Resource> viewEvidence(
            @PathVariable("evidenceId") Long evidenceId,
            HttpSession session) {

        OfficialUser official =
                (OfficialUser) session.getAttribute("official");

        if (official == null ||
                !Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
            return ResponseEntity.status(401).build();
        }

        ComplaintEvidence evidence =
                evidenceService.getEvidenceById(evidenceId);

        if (evidence == null || evidence.getCompletion() == null) {
            return ResponseEntity.notFound().build();
        }

        ComplaintCompletion completion = evidence.getCompletion();

        ReportIssue complaint =ris.getComplaintById(completion.getComplaintId());

        if (complaint == null ||
                complaint.getOfficialEmail() == null ||
                !complaint.getOfficialEmail().equalsIgnoreCase(
                        official.getOfficialEmail())) {
            return ResponseEntity.status(403).build();
        }

        try {
            Path uploadRoot = Paths.get("uploads")
                    .toAbsolutePath()
                    .normalize();

            Path filePath = uploadRoot
                    .resolve(evidence.getFilePath())
                    .normalize();

            // Prevent access outside the uploads directory.
            if (!filePath.startsWith(uploadRoot) ||
                    !Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

            if (evidence.getFileType() != null) {
                try {
                    mediaType = MediaType.parseMediaType(
                            evidence.getFileType());
                } catch (Exception ex) {
                    mediaType = MediaType.APPLICATION_OCTET_STREAM;
                }
            }

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" +
                                    resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
