package com.lokvanta.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lokvanta.entity.ContractorUser;
import com.lokvanta.repo.IssueContractorRepository;

//Contractor complaint service

@Service
public class ComplaintService {
	@Autowired
	private IssueContractorRepository issue;
	
	public List<ContractorUser> getComplaintsByCategory(String category){
		 return issue.findByServiceCategory(category);
	}
	 public List<ContractorUser> getAllComplaints() {
	        return issue.findAll();
	    }
	 public ContractorUser saveComplaint(ContractorUser cu) {
	        return issue.save(cu);
	    }

}
