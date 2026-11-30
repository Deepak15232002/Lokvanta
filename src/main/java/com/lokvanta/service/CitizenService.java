package com.lokvanta.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.lokvanta.entity.CitizenUser;
import com.lokvanta.repo.CitizenRepo;

@Service
public class CitizenService {

    private final CitizenRepo citizenRepo;
    @Autowired
    private PasswordEncoder pe;

    public CitizenService(CitizenRepo citizenRepo) {
        this.citizenRepo = citizenRepo;
    }
    //save data
    public CitizenUser saveCitizen(CitizenUser citizen) {
    	citizen.setPassword(pe.encode(citizen.getPassword()));
        return citizenRepo.save(citizen);
    }
    //duplicate emails
    public boolean emailExists(String email) {
        return citizenRepo.existsByEmail(email);
    }
    //duplicate phone numbers
    public boolean phoneExists(String phoneNumber) {
        return citizenRepo.existsByPhoneNumber(phoneNumber);
    }
    //find by email for login
    public CitizenUser getCitizenByEmail(String email) {
    	return citizenRepo.findByEmail(email);
    }
}
