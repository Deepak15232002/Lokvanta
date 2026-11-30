package com.lokvanta.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="Citizen_User")
public class CitizenUser {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int citizenId;
	@Column(nullable=false)
	private String fullName;
	@Column(nullable=false,unique = true)
	private String email;
	@Column(nullable=false)
	private String phoneNumber;
	@Column(nullable=false)
	private String address;
	@Column(nullable=false)
	private String password;
	
	public CitizenUser() {
	}	
	
	
	public int getCitizenId() {
		return citizenId;
	}
	public void setCitizenId(int citizenId) {
		this.citizenId = citizenId;
	}
	
	public String getFullName() {
		return fullName;
	}
	
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getPhoneNumber() {
	    return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
	    this.phoneNumber = phoneNumber;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	
}
