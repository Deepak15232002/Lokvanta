
package com.lokvanta.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lokvanta.entity.ComplaintCompletion;
import com.lokvanta.entity.ContractorUser;
import com.lokvanta.entity.IssueEvidence;
import com.lokvanta.entity.ReportIssue;
import com.lokvanta.service.ComplaintCompletionService;
import com.lokvanta.service.ContractorService;
import com.lokvanta.service.IssueEvidenceService;
import com.lokvanta.service.ReportIssueService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/lokvanta")
public class ContractorController {

    @Autowired
    private ContractorService contractorService;

    @Autowired
    private PasswordEncoder pe;

    @Autowired
    private ReportIssueService ris;

    @Autowired
    private IssueEvidenceService issueEvidenceService;

    @Autowired
    private ComplaintCompletionService completionService;

   

    @PostMapping("/contractor_register")
    public String registerContractor(
            @RequestParam("contractorName") String name,
            @RequestParam("contractorEmail") String email,
            @RequestParam("contractorNumber") String phone,
            @RequestParam("serviceCategory") String serviceCategory,
            @RequestParam("address") String address,
            @RequestParam("experience") String experience,
            @RequestParam("contractorPassword") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            Model m,
            HttpSession session) {

        // Full name validation
        if (name == null || name.trim().length() < 3) {
            m.addAttribute("contractorError","Name must contain at least 3 characters");
            return "register";
        }

        // Email validation
        if (email == null || email.trim().isEmpty()) {
            m.addAttribute("contractorError", "Email is required");
            return "register";
        }

        email = email.trim().toLowerCase();

        // Duplicate email check
        if (contractorService.emailExists(email)) {
            m.addAttribute("contractorError","Email is already registered");
            return "register";
        }

        // Phone validation
        if (phone == null || !phone.matches("[0-9]{10}")) {
            m.addAttribute("contractorError","Enter a valid 10-digit phone number");
            return "register";
        }

        // Duplicate phone check
        if (contractorService.phoneExists(phone)) {
            m.addAttribute("contractorError","This phone number is already registered");
            return "register";
        }

        // Password validation
        if (password == null || password.trim().isEmpty()) {
            m.addAttribute("contractorError", "Password is required");
            return "register";
        }

        // Confirm password validation
        if (confirmPassword == null ||
                !password.equals(confirmPassword)) {

            m.addAttribute("contractorError",
                    "Passwords do not match");
            return "register";
        }

        // Password length validation
        if (password.length() < 8) {
            m.addAttribute("contractorError",
                    "Password must contain at least 8 characters");
            return "register";
        }

        // Create contractor object
        ContractorUser contractor = new ContractorUser();

        contractor.setContractorName(name.trim());
        contractor.setContractorEmail(email);
        contractor.setContractorNumber(phone);
        contractor.setServiceCategory(serviceCategory);
        contractor.setAddress(address);
        contractor.setExperience(experience);

        // Encrypt password
        contractor.setPassword(pe.encode(password));

        // Save contractor
        ContractorUser savedContractor;

        try {

            savedContractor =contractorService.saveContractor(contractor);

        } catch (org.springframework.dao.DataIntegrityViolationException ex) {

            m.addAttribute("contractorError","Registration failed. Please check your details.");

            return "register";
        }

        // Create session
        session.setAttribute("loggedIn", true);
        session.setAttribute("contractor", savedContractor);

        return "success";
    }


    // -----------------------------------------
    // CONTRACTOR LOGIN
    // -----------------------------------------

    @PostMapping("/contractor_login")
    public String loginContractor(
            @RequestParam("contractorEmail") String email,
            @RequestParam("contractorPassword") String password,
            Model model,
            HttpSession session) {

        ContractorUser contractor =contractorService.getContractorByEmail(email.trim().toLowerCase());

        // Check email
        if (contractor == null) {
            model.addAttribute("contractorLoginError","Email is not registered");
            return "login";
        }

        // Check password
        boolean passwordMatch =pe.matches(password, contractor.getPassword());

        if (!passwordMatch) {
            model.addAttribute("contractorLoginError","Invalid password");
            return "login";
        }

        // Create session
        session.setAttribute("loggedIn", true);
        session.setAttribute("contractor", contractor);

        session.removeAttribute("citizen");
        session.removeAttribute("official");

        return "dashboard";
    }


 

    @GetMapping("/contractor/complaints")
    public String contractorComplaints(
            HttpSession session,
            Model model) {

        // Get logged-in contractor
        ContractorUser contractor =(ContractorUser) session.getAttribute("contractor");

        // Validate session
        if (contractor == null ||!Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
            return "redirect:/lokvanta/login";
        }

        // Get complaints assigned to this contractor
        List<ReportIssue> complaints =ris.getComplaintsByContractorEmail(contractor.getContractorEmail());

        // Store original complaint evidence
        Map<Long, List<IssueEvidence>> evidenceByComplaint =new HashMap<>();

        // Store latest completion record for each complaint
        Map<Long, ComplaintCompletion> latestCompletionByComplaint =new HashMap<>();

        for (ReportIssue complaint : complaints) {
            Long complaintId = complaint.getComplaintId();
            // Load original complaint evidence
            List<IssueEvidence> evidenceList =issueEvidenceService.getEvidenceByComplaintId(complaintId);

            evidenceByComplaint.put(complaintId,evidenceList != null ? evidenceList : new java.util.ArrayList<>());

            // Load all contractor completion records
            List<ComplaintCompletion> completions =completionService.getByComplaintId(complaintId);

            // Find the latest completion record
            if (completions != null && !completions.isEmpty()) {

                ComplaintCompletion latestCompletion =completions.stream().filter(c -> c.getCompletionId() != null).max((c1, c2) ->c1.getCompletionId().compareTo(c2.getCompletionId())).orElse(null);

                if (latestCompletion != null) {

                    latestCompletionByComplaint.put(
                            complaintId,
                            latestCompletion
                    );
                }
            }
        }

        // Send data to Thymeleaf
        model.addAttribute("complaints", complaints);

        model.addAttribute("evidenceByComplaint", evidenceByComplaint);

        model.addAttribute("latestCompletionByComplaint",latestCompletionByComplaint);

        model.addAttribute("contractor", contractor);

        model.addAttribute("newComplaintCount", complaints.size());

        return "contractor-complaints";
    }


   

    @GetMapping("/contractor/dashboard")
    public String contractorDashboard(
            HttpSession session,
            Model model) {

        ContractorUser contractor =(ContractorUser) session.getAttribute("contractor");

        // Check contractor login session
        if (contractor == null ||!Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {

            return "redirect:/lokvanta/login";
        }

        model.addAttribute("contractor", contractor);

        return "dashboard";
    }

}