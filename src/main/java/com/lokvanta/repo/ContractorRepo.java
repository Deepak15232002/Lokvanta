package com.lokvanta.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lokvanta.entity.ContractorUser;

public interface ContractorRepo extends JpaRepository<ContractorUser, Integer> {

    boolean existsByContractorEmail(String contractorEmail);

    boolean existsByContractorNumber(String contractorNumber);

    ContractorUser findByContractorEmail(String contractorEmail);
    
    List<ContractorUser> findByServiceCategory(String serviceCategory);
    
}