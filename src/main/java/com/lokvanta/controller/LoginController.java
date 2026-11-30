package com.lokvanta.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lokvanta.entity.CitizenUser;
import com.lokvanta.service.CitizenService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/lokvanta")
public class LoginController {
	
	@Autowired
	private CitizenService cs;
	@Autowired
	private PasswordEncoder pe;
	
	@PostMapping("/loginCitizen")
	public String loginCitizen(@RequestParam("email") String email,@RequestParam("password") String password,Model m,HttpSession session) {
		CitizenUser cu=cs.getCitizenByEmail(email);
		
		//Email validation
		if(cu == null) {
		    m.addAttribute("error","You are not registered. Please register first and then login.");
		    return "login";
		}
		  // BCrypt password validation
		if (!pe.matches(password, cu.getPassword())) {
		    m.addAttribute("error","Invalid Email or Password");
		    return "login";
		}
		session.setAttribute("loggedIn", true);
		session.setAttribute("citizen", cu);
		String redirect =(String) session.getAttribute("redirectAfterLogin");
		if(redirect != null){
		    session.removeAttribute("redirectAfterLogin");
		    session.removeAttribute("fromReportIssue");
		    return "redirect:" + redirect;
		}
		return "dashboard";

	}
}
