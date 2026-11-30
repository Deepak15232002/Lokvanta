package com.lokvanta.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lokvanta.entity.CitizenUser;

public interface CitizenRepo extends JpaRepository<CitizenUser, Integer>{
	     boolean existsByEmail(String email);

	    boolean existsByPhoneNumber(String phoneNumber);
	    
	    CitizenUser findByEmail(String email);
}
