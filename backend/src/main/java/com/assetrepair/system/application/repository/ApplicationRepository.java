package com.assetrepair.system.application.repository;

import com.assetrepair.system.application.entity.Application;
import com.assetrepair.system.common.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByApplicantId(Long applicantId, Pageable pageable);

    Page<Application> findByApplicantIdAndStatus(Long applicantId, ApplicationStatus status, Pageable pageable);

    List<Application> findByStatusAndApplicant_Department(ApplicationStatus status, String department);

    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);

    Page<Application> findByStatusAndApproverId(ApplicationStatus status, Long approverId, Pageable pageable);
}
