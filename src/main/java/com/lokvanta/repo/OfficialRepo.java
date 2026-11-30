package com.lokvanta.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.lokvanta.entity.OfficialUser;
import org.springframework.data.jpa.repository.Query;

public interface OfficialRepo
        extends JpaRepository<OfficialUser, Integer> {

    boolean existsByOfficialEmail(String officialEmail);

    boolean existsByEmployeeId(String employeeId);

    @Query("SELECT o FROM OfficialUser o WHERE o.officialEmail = :officialEmail")
	OfficialUser findByOfficialEmail(String officialEmail);
}