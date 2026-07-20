package com.assetrepair.system.application.repository;

import com.assetrepair.system.application.entity.Application;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.enums.ApplicationStatus;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ApplicationRepositoryTest {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    private User employee1;
    private User employee2;
    private User leader;

    @BeforeEach
    void setUp() {
        employee1 = userRepository.save(User.builder()
                .username("emp1")
                .password("pass")
                .realName("员工A")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .build());

        employee2 = userRepository.save(User.builder()
                .username("emp2")
                .password("pass")
                .realName("员工B")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .build());

        leader = userRepository.save(User.builder()
                .username("leader1")
                .password("pass")
                .realName("领导A")
                .role(UserRole.DEPT_LEADER)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .build());
    }

    @Test
    void testFindByApplicantId() {
        // Arrange
        applicationRepository.save(Application.builder()
                .applicant(employee1)
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB")
                .reason("工作需求")
                .status(ApplicationStatus.PENDING)
                .build());

        applicationRepository.save(Application.builder()
                .applicant(employee1)
                .brandRequested("Lenovo")
                .specRequested("R7, 32GB")
                .status(ApplicationStatus.EXECUTING)
                .build());

        applicationRepository.save(Application.builder()
                .applicant(employee2)
                .brandRequested("HP")
                .specRequested("i5, 8GB")
                .status(ApplicationStatus.PENDING)
                .build());

        // Act
        Page<Application> result = applicationRepository.findByApplicantId(employee1.getId(), PageRequest.of(0, 10));

        // Assert
        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().stream()
                .allMatch(a -> a.getApplicant().getId().equals(employee1.getId())));
    }

    @Test
    void testFindByStatusAndApplicant_Department() {
        // Arrange
        applicationRepository.save(Application.builder()
                .applicant(employee1)
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB")
                .status(ApplicationStatus.PENDING)
                .build());

        applicationRepository.save(Application.builder()
                .applicant(employee2)
                .brandRequested("Lenovo")
                .specRequested("R7, 32GB")
                .status(ApplicationStatus.PENDING)
                .build());

        applicationRepository.save(Application.builder()
                .applicant(employee1)
                .brandRequested("HP")
                .specRequested("i5, 8GB")
                .status(ApplicationStatus.EXECUTING)
                .build());

        // Act
        List<Application> pendingDept = applicationRepository
                .findByStatusAndApplicant_Department(ApplicationStatus.PENDING, "技术部");

        List<Application> executingDept = applicationRepository
                .findByStatusAndApplicant_Department(ApplicationStatus.EXECUTING, "技术部");

        // Assert
        assertEquals(2, pendingDept.size());
        assertEquals(1, executingDept.size());
        assertTrue(pendingDept.stream()
                .allMatch(a -> a.getStatus() == ApplicationStatus.PENDING));
    }

    @Test
    void testFindByStatus() {
        // Arrange
        applicationRepository.save(Application.builder()
                .applicant(employee1)
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB")
                .status(ApplicationStatus.PENDING)
                .build());

        applicationRepository.save(Application.builder()
                .applicant(employee2)
                .brandRequested("Lenovo")
                .specRequested("R7, 32GB")
                .status(ApplicationStatus.PENDING)
                .build());

        applicationRepository.save(Application.builder()
                .applicant(employee1)
                .brandRequested("HP")
                .specRequested("i5, 8GB")
                .status(ApplicationStatus.EXECUTING)
                .build());

        // Act
        Page<Application> pendingPage = applicationRepository
                .findByStatus(ApplicationStatus.PENDING, PageRequest.of(0, 10));

        Page<Application> executingPage = applicationRepository
                .findByStatus(ApplicationStatus.EXECUTING, PageRequest.of(0, 10));

        // Assert
        assertEquals(2, pendingPage.getTotalElements());
        assertEquals(1, executingPage.getTotalElements());
    }
}
