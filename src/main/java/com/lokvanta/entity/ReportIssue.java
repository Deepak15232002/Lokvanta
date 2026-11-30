package com.lokvanta.entity;


import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="Report_Issues")
public class ReportIssue {
	
	//A. Issue Details
	 @Id
	 @GeneratedValue(strategy = GenerationType.IDENTITY)
	 private Long complaintId;
	 @Column
	 @NotBlank(message = "Category is required")
	 private String category;
	 @Column(length = 1000)
	 @NotBlank(message = "Description is required")
	 @Size(min = 10, max = 1000)
	private String description;
	 @Column
	private String priority;
	 
	 //B. Exact Issue Address
	 @Column
	private String buildingNumber;
	 @Column(nullable=false)
	 @NotBlank(message = "Street Name is required")
	private String streetName;
	 @Column(nullable=false)
	 @NotBlank(message = "Locality is required")
	private String locality;
	 @Column
	private String landmark;
	@Column(nullable=false)
	@NotBlank(message = "City is required")
	private String city;
	@Column(nullable=false)
	@NotBlank(message = "State is required")
	private String state;
	@Column(nullable=false)
	@NotBlank(message = "Pincode is required")
	@Pattern(regexp = "\\d{6}", message = "Pincode must be 6 digits")
	private String pincode;
	
	
	
	// C. Assign to an Official
	private String officialName;
	private String officialEmail;

	private String evidenceFile;
	@Column(nullable = false)
	private String status;    
	@Column(nullable = false)
	private String citizenEmail;
	@Column(nullable = false)
	private LocalDateTime complaintDate;
	@Transient
	private Integer officialComplaintNumber;
	
	@Column
	private Integer assignedContractorId;

	@Column
	private String assignedContractorEmail;

	@Column
	private LocalDateTime statusUpdatedAt;
	
	

	public String getAssignedContractorEmail() {
		return assignedContractorEmail;
	}

	public void setAssignedContractorEmail(String assignedContractorEmail) {
		this.assignedContractorEmail = assignedContractorEmail;
	}

	public LocalDateTime getStatusUpdatedAt() {
		return statusUpdatedAt;
	}

	public void setStatusUpdatedAt(LocalDateTime statusUpdatedAt) {
		this.statusUpdatedAt = statusUpdatedAt;
	}

	public Integer getOfficialComplaintNumber() {
		return officialComplaintNumber;
	}

	public void setOfficialComplaintNumber(Integer officialComplaintNumber) {
		this.officialComplaintNumber = officialComplaintNumber;
	}

	@PrePersist
	public void prePersist() {
	    this.complaintDate = LocalDateTime.now();
	    if(this.status == null || this.status.isEmpty()) {
	        this.status = "Pending";
	    }
	}

	public ReportIssue() {}
	
	public Long getComplaintId() {
		return complaintId;
	}
	public void setComplaintId(Long complaintId) {
		this.complaintId = complaintId;
	}
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getPriority() {
		return priority;
	}
	public void setPriority(String priority) {
		this.priority = priority;
	}
	public String getBuildingNumber() {
		return buildingNumber;
	}
	public void setBuildingNumber(String buildingNumber) {
		this.buildingNumber = buildingNumber;
	}
	public String getStreetName() {
		return streetName;
	}
	public void setStreetName(String streetName) {
		this.streetName = streetName;
	}
	public String getLocality() {
		return locality;
	}
	public void setLocality(String locality) {
		this.locality = locality;
	}
	public String getLandmark() {
		return landmark;
	}
	public void setLandmark(String landmark) {
		this.landmark = landmark;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getPincode() {
		return pincode;
	}
	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
	public String getOfficialName() {
		return officialName;
	}
	public void setOfficialName(String officialName) {
		this.officialName = officialName;
	}
	public String getOfficialEmail() {
		return officialEmail;
	}
	public void setOfficialEmail(String officialEmail) {
		this.officialEmail = officialEmail;
	}
	public String getEvidenceFile() {
		return evidenceFile;
	}
	public void setEvidenceFile(String evidenceFile) {
		this.evidenceFile = evidenceFile;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getCitizenEmail() {
		return citizenEmail;
	}
	public void setCitizenEmail(String citizenEmail) {
		this.citizenEmail = citizenEmail;
	}
	public LocalDateTime getComplaintDate() {
	    return complaintDate;
	}

	public void setComplaintDate(LocalDateTime complaintDate) {
	    this.complaintDate = complaintDate;
	}

	}

