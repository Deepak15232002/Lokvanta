package com.lokvanta.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lokvanta.entity.ContractorUser;

public interface IssueContractorRepository extends JpaRepository<ContractorUser, Integer>{
	List<ContractorUser> findByServiceCategory(String serviceCategory);
}
