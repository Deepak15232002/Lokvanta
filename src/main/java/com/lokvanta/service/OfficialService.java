package com.lokvanta.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.lokvanta.entity.OfficialUser;
import com.lokvanta.repo.OfficialRepo;


@Service
public class OfficialService {

    private final OfficialRepo officialRepo;
    @Autowired
    private PasswordEncoder pe;
    

    public OfficialService(OfficialRepo officialRepo) {
        this.officialRepo = officialRepo;
    }

    public OfficialUser saveOfficial(OfficialUser official) {
    	official.setPassword(pe.encode(official.getPassword()));
        return officialRepo.save(official);
    }

    public boolean emailExists(String email) {
        return officialRepo.existsByOfficialEmail(email);
    }

    public boolean employeeIdExists(String employeeId) {
        return officialRepo.existsByEmployeeId(employeeId);
    }

    public OfficialUser getOfficialByEmail(String email) {
        return officialRepo.findByOfficialEmail(email);
    }
}