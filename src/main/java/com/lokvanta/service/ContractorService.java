
package com.lokvanta.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.lokvanta.entity.ContractorUser;
import com.lokvanta.repo.ContractorRepo;

@Service
public class ContractorService {

    private final ContractorRepo contractorRepo;

    @Autowired
    private PasswordEncoder pe;

    public ContractorService(ContractorRepo contractorRepo) {
        this.contractorRepo = contractorRepo;
    }

    public ContractorUser saveContractor(ContractorUser contractor) {
        contractor.setPassword(contractor.getPassword());
        return contractorRepo.save(contractor);
    }

    public boolean emailExists(String email) {
        return contractorRepo.existsByContractorEmail(email);
    }

    public boolean phoneExists(String phoneNumber) {
        return contractorRepo.existsByContractorNumber(phoneNumber);
    }

    public ContractorUser getContractorByEmail(String email) {
        return contractorRepo.findByContractorEmail(email);
    }

    public List<ContractorUser> getContractorsByCategory(String category) {
        return contractorRepo.findByServiceCategory(category);
    }

    // Get contractor using contractor ID
    public ContractorUser getContractorById(Integer contractorId) {
        return contractorRepo.findById(contractorId).orElse(null);
    }
}
