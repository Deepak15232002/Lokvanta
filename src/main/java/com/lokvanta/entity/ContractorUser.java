package com.lokvanta.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Contractor_User")
public class ContractorUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int contractorId;

    @Column(nullable = false)
    private String contractorName;

    @Column(nullable = false, unique = true)
    private String contractorEmail;

    @Column(nullable = false, unique = true)
    private String contractorNumber;
    
    @Column(nullable = false)
	private String serviceCategory;
    @Column(nullable = false)
    private String address;
    @Column
    private String experience;

    @Column(nullable = false)
    private String password;

    public ContractorUser() {
    }
    
    public String getServiceCategory() {
  		return serviceCategory;
  	}

  	public void setServiceCategory(String serviceCategory) {
  		this.serviceCategory = serviceCategory;
  	}

  	public String getAddress() {
  		return address;
  	}

  	public void setAddress(String address) {
  		this.address = address;
  	}

  	public String getExperience() {
  		return experience;
  	}

  	public void setExperience(String experience) {
  		this.experience = experience;
  	}

    public int getContractorId() {
        return contractorId;
    }

    public void setContractorId(int contractorId) {
        this.contractorId = contractorId;
    }

    public String getContractorName() {
        return contractorName;
    }

    public void setContractorName(String contractorName) {
        this.contractorName = contractorName;
    }

    public String getContractorEmail() {
        return contractorEmail;
    }

    public void setContractorEmail(String contractorEmail) {
        this.contractorEmail = contractorEmail;
    }

    public String getContractorNumber() {
        return contractorNumber;
    }

    public void setContractorNumber(String contractorNumber) {
        this.contractorNumber = contractorNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}