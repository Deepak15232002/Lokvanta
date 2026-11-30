package com.lokvanta.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lokvanta.entity.CitizenUser;
import com.lokvanta.entity.ContractorUser;
import com.lokvanta.entity.OfficialUser;
import com.lokvanta.service.CitizenService;
import com.lokvanta.service.ReportIssueService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/lokvanta")
public class HomeController {
	@Autowired
	private CitizenService cs;
	@Autowired
	private ReportIssueService ris;
	
	@GetMapping("/home")
	public String home(HttpSession session, Model m) {
		
		m.addAttribute("totalComplaints",ris.getTotalComplaints());

	    m.addAttribute("pendingComplaints",ris.getPendingComplaints());

	    m.addAttribute("resolvedComplaints",ris.getResolvedComplaints());

	    m.addAttribute("inProgressComplaints", ris.getInProgressComplaints());

	    boolean loggedIn =session.getAttribute("loggedIn") != null;

	    CitizenUser citizen =(CitizenUser) session.getAttribute("citizen");
	    ContractorUser contractor=(ContractorUser) session.getAttribute("contractor");
	    OfficialUser official =(OfficialUser) session.getAttribute("official");

	    m.addAttribute("loggedIn", loggedIn);
	    m.addAttribute("citizen", citizen);
	    m.addAttribute("contractor", contractor);
	    m.addAttribute("official", official);
	    return "Home";
	}
	
	@GetMapping("/register")
	public String register() {
		return "register";
	}
	
	 @GetMapping("/login")
	    public String login() {
	        return "login";
	    }
	 @GetMapping("/report-issue")
	 public String reportIssue() {
		 return "report-issue";
	 }
	 
	 @GetMapping("/profile")
	 public String profile(HttpSession session, Model m) {

	     CitizenUser citizen =(CitizenUser) session.getAttribute("citizen");

	     ContractorUser contractor =(ContractorUser) session.getAttribute("contractor");

	     OfficialUser official =(OfficialUser) session.getAttribute("official");

	     if (citizen != null) {
	         m.addAttribute("userType", "citizen");
	         m.addAttribute("citizen", citizen);
	         return "profile";
	     }

	     if (contractor != null) {
	         m.addAttribute("userType", "contractor");
	         m.addAttribute("contractor", contractor);
	         return "profile";
	     }

	     if (official != null) {
	         m.addAttribute("userType", "official");
	         m.addAttribute("official", official);
	         return "profile";
	     }

	     return "redirect:/lokvanta/login";
	 }
	 
	 @GetMapping("/logout")
	 public String logout(HttpSession session) {

	     // Clear the current user's session
	     session.invalidate();

	     // Redirect to the home page
	     return "redirect:/lokvanta/home";
	 }
	 
	 @PostMapping("/registerCitizen")
	 public String registerCitizen(@ModelAttribute CitizenUser cu,@RequestParam("confirmPassword") String confromPassowrd,Model m
			 ,HttpSession session) {
		 
		//full name validation
		 if(cu.getFullName().length()<3) {
			 m.addAttribute("error","Name must contain at least 3 characters");
			 return "register";
		 }
		 //check mail
		 if(cu.getEmail()==null|| cu.getEmail().trim().isEmpty()) {
			 m.addAttribute("error","Email is required");
			 return "register";
		 }
		 
		 //Duplicate email check 
		 if(cs.emailExists(cu.getEmail())){
			 m.addAttribute("error", "Email is Already Registered");
			 return "register";
		 }
		 
		
		 //phone number validation
		 if(cu.getPhoneNumber()==null||!cu.getPhoneNumber().matches("[0-9]{10}")) {
			 m.addAttribute("error","Enter valid 10 digits phone Number");
			 return "register";
		 }
		 
		 if (cs.phoneExists(cu.getPhoneNumber())) {
			    m.addAttribute("error", "This phone number is already registered. Please use another number.");
			    return "register";
			}
		 
		 //address validation
		 if(cu.getAddress()==null||cu.getAddress().trim().isEmpty()) {
			 m.addAttribute("error","Address is required");
			 return "register";
		 }
		 
		 //password validation
		 if(cu.getPassword()==null||cu.getPassword().trim().isEmpty()) {
			 m.addAttribute("error","Password is Required");
			 return "register";
		 }
		 
		 //conform password validation
		 if(!cu.getPassword().equals(confromPassowrd)) {
			 m.addAttribute("error","Password doesnot matched");
			 return "register";
		 }
		 
		 //Strong password
		 if(cu.getPassword().length()<8) {
			 m.addAttribute("error","password must be above 8 characters ");
			 return "register";
		 }
		 
		// Save data into MySQL
		 CitizenUser savedCitizen = cs.saveCitizen(cu);

		 // Create session
		 session.setAttribute("loggedIn", true);
		 session.setAttribute("citizen", savedCitizen);

		 // Open success page
		 return "success";
	 }
}

