package com.lokvanta.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.lokvanta.entity.ReportIssue;
import com.lokvanta.service.ReportIssueService;

@RestController
@RequestMapping("/lokvanta")
public class ReportIssueRestController {

    @Autowired
    private ReportIssueService ris;

    @GetMapping("/all")
    public List<ReportIssue> getAllComplaints() {

        return ris.getAllComplaints();
    }

    @GetMapping("/{id}")
    public ReportIssue getComplaintById(
            @PathVariable Long id) {

        return ris.getComplaintById(id);
    }

    @DeleteMapping("/{id}")
    public String deleteComplaint(
            @PathVariable Long id) {

        ris.deleteComplaint(id);

        return "Complaint Deleted Successfully";
    }
}