package com.assetrepair.system.application.service;

import com.assetrepair.system.application.dto.*;
import com.assetrepair.system.application.entity.Application;
import com.assetrepair.system.application.repository.ApplicationRepository;
import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.ApplicationStatus;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private User createEmployee(Long id, String dept) {
        return User.builder()
                .id(id)
                .username("emp" + id)
                .realName("员工" + id)
                .role(UserRole.EMPLOYEE)
                .department(dept)
                .status(UserStatus.ACTIVE)
                .build();
    }

    private User createLeader(Long id, String dept) {
        return User.builder()
                .id(id)
                .username("leader" + id)
                .realName("领导" + id)
                .role(UserRole.DEPT_LEADER)
                .department(dept)
                .status(UserStatus.ACTIVE)
                .build();
    }

    private User createITAdmin(Long id) {
        return User.builder()
                .id(id)
                .username("itadmin" + id)
                .realName("管理员" + id)
                .role(UserRole.IT_ADMIN)
                .department("IT部")
                .status(UserStatus.ACTIVE)
                .build();
    }

    private Application createApplication(Long id, User applicant, ApplicationStatus status,
                                           User approver, User itHandler, Asset asset) {
        Application.ApplicationBuilder builder = Application.builder()
                .id(id)
                .applicant(applicant)
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB, 512GB SSD")
                .reason("工作需求")
                .status(status)
                .createdAt(LocalDateTime.now());

        if (approver != null) {
            builder.approver(approver);
            builder.approveComment("同意");
            builder.approveDate(LocalDateTime.now());
        }

        if (itHandler != null) {
            builder.itHandler(itHandler);
            builder.executeDate(LocalDateTime.now());
        }

        if (asset != null) {
            builder.resultedAsset(asset);
        }

        return builder.build();
    }

    private Asset createAsset(Long id) {
        return Asset.builder()
                .id(id)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(createITAdmin(3L))
                .registeredDate(LocalDate.now())
                .build();
    }

    @Test
    void testCreate_Success() {
        // Arrange
        User employee = createEmployee(1L, "技术部");
        User leader = createLeader(2L, "技术部");
        ApplicationCreateRequest request = ApplicationCreateRequest.builder()
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB, 512GB SSD")
                .reason("工作需求")
                .approverId(2L) // 普通员工必须选择本部门领导
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(userRepository.findById(2L)).thenReturn(Optional.of(leader));

        Application saved = createApplication(1L, employee, ApplicationStatus.PENDING, leader, null, null);
        when(applicationRepository.save(any(Application.class))).thenReturn(saved);

        // Act
        ApplicationResponse result = applicationService.create(request, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Dell", result.getBrandRequested());
        assertEquals(ApplicationStatus.PENDING, result.getStatus());
        assertEquals("员工1", result.getApplicant().getRealName());

        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void testApprove_PendingToExecuting_Success() {
        // Arrange
        User leader = createLeader(2L, "技术部");
        User employee = createEmployee(1L, "技术部");
        Application application = createApplication(1L, employee, ApplicationStatus.PENDING, leader, null, null);

        ApproveRequest request = ApproveRequest.builder()
                .approved(true)
                .comment("同意申请")
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(leader));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApplicationResponse result = applicationService.approve(1L, request, 2L);

        // Assert
        assertNotNull(result);
        assertEquals(ApplicationStatus.EXECUTING, result.getStatus());
        assertEquals("领导2", result.getApprover().getRealName());
        assertNotNull(result.getApproveDate());

        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void testApprove_PendingToRejected_Success() {
        // Arrange
        User leader = createLeader(2L, "技术部");
        User employee = createEmployee(1L, "技术部");
        Application application = createApplication(1L, employee, ApplicationStatus.PENDING, leader, null, null);

        ApproveRequest request = ApproveRequest.builder()
                .approved(false)
                .comment("条件不符合，驳回")
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(leader));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApplicationResponse result = applicationService.approve(1L, request, 2L);

        // Assert
        assertNotNull(result);
        assertEquals(ApplicationStatus.REJECTED, result.getStatus());
        assertEquals("条件不符合，驳回", result.getApproveComment());

        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void testApprove_RejectedWithoutComment_ThrowsException() {
        // Arrange
        User leader = createLeader(2L, "技术部");
        User employee = createEmployee(1L, "技术部");
        Application application = createApplication(1L, employee, ApplicationStatus.PENDING, leader, null, null);

        ApproveRequest request = ApproveRequest.builder()
                .approved(false)
                .comment(null)
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(leader));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.approve(1L, request, 2L));
        assertEquals(400, exception.getCode());
        assertEquals("驳回时必须填写审批意见", exception.getMessage());

        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    void testApprove_NonPendingStatus_ThrowsException() {
        // Arrange
        User leader = createLeader(2L, "技术部");
        User employee = createEmployee(1L, "技术部");
        Application application = createApplication(1L, employee, ApplicationStatus.EXECUTING, null, null, null);

        ApproveRequest request = ApproveRequest.builder()
                .approved(true)
                .comment("同意")
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(leader));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.approve(1L, request, 2L));
        assertEquals("该申请当前状态不可审批", exception.getMessage());

        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    void testExecute_ExecutingToCompleted_Success() {
        // Arrange
        User itAdmin = createITAdmin(3L);
        User employee = createEmployee(1L, "技术部");
        User leader = createLeader(2L, "技术部");
        Asset asset = createAsset(10L);
        Application application = createApplication(1L, employee, ApplicationStatus.EXECUTING, leader, null, null);

        ExecuteRequest request = ExecuteRequest.builder()
                .assetId(10L)
                .build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(itAdmin));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(assetRepository.findById(10L)).thenReturn(Optional.of(asset));
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ApplicationResponse result = applicationService.execute(1L, request, 3L);

        // Assert
        assertNotNull(result);
        assertEquals(ApplicationStatus.COMPLETED, result.getStatus());
        assertEquals("管理员3", result.getItHandler().getRealName());
        assertNotNull(result.getExecuteDate());
        assertNotNull(result.getResultedAsset());
        assertEquals(10L, result.getResultedAsset().getId());
        assertEquals("PC-202607-001", result.getResultedAsset().getAssetCode());

        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void testExecute_NonExecutingStatus_ThrowsException() {
        // Arrange
        User itAdmin = createITAdmin(3L);
        User employee = createEmployee(1L, "技术部");
        Application application = createApplication(1L, employee, ApplicationStatus.PENDING, null, null, null);

        ExecuteRequest request = ExecuteRequest.builder()
                .assetId(10L)
                .build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(itAdmin));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.execute(1L, request, 3L));
        assertEquals("该申请当前状态不可执行", exception.getMessage());

        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    void testGetMyApplications_WithStatusFilter_Success() {
        // Arrange
        User employee = createEmployee(1L, "技术部");
        Pageable pageable = PageRequest.of(0, 10);
        Application application = createApplication(1L, employee, ApplicationStatus.PENDING, null, null, null);
        Page<Application> appPage = new PageImpl<>(List.of(application));

        when(userRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(applicationRepository.findByApplicantIdAndStatus(eq(1L), eq(ApplicationStatus.PENDING), eq(pageable)))
                .thenReturn(appPage);

        // Act
        Page<ApplicationResponse> result = applicationService.getMyApplications(1L, "PENDING", pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(ApplicationStatus.PENDING, result.getContent().get(0).getStatus());

        verify(applicationRepository).findByApplicantIdAndStatus(1L, ApplicationStatus.PENDING, pageable);
    }

    @Test
    void testGetMyApplications_WithoutStatusFilter_Success() {
        // Arrange
        User employee = createEmployee(1L, "技术部");
        Pageable pageable = PageRequest.of(0, 10);
        Application application = createApplication(1L, employee, ApplicationStatus.PENDING, null, null, null);
        Page<Application> appPage = new PageImpl<>(List.of(application));

        when(userRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(applicationRepository.findByApplicantId(1L, pageable)).thenReturn(appPage);

        // Act
        Page<ApplicationResponse> result = applicationService.getMyApplications(1L, null, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(applicationRepository).findByApplicantId(1L, pageable);
    }

    @Test
    void testGetPendingByDept_InformationEmployeeGetsOnlyOwnAssignedApplications() {
        User informationEmployee = createEmployee(3L, "信息部");
        User applicant = createEmployee(1L, "技术部");
        Pageable pageable = PageRequest.of(0, 10);
        Application application = createApplication(1L, applicant, ApplicationStatus.PENDING,
                informationEmployee, null, null);
        Page<Application> applicationPage = new PageImpl<>(List.of(application), pageable, 1);

        when(userRepository.findById(3L)).thenReturn(Optional.of(informationEmployee));
        when(applicationRepository.findByStatusAndApproverId(ApplicationStatus.PENDING, 3L, pageable))
                .thenReturn(applicationPage);

        Page<ApplicationResponse> result = applicationService.getPendingByDept(3L, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getId());
        verify(applicationRepository).findByStatusAndApproverId(ApplicationStatus.PENDING, 3L, pageable);
        verify(applicationRepository, never()).findByStatusAndApproverId(eq(ApplicationStatus.PENDING),
                argThat(id -> !Long.valueOf(3L).equals(id)), eq(pageable));
    }

    @Test
    void testApprove_InformationEmployeeAssignedAsApproverCanApprove() {
        User informationEmployee = createEmployee(3L, "信息部");
        User applicant = createEmployee(1L, "技术部");
        Application application = createApplication(1L, applicant, ApplicationStatus.PENDING,
                informationEmployee, null, null);
        ApproveRequest request = ApproveRequest.builder().approved(true).comment("同意申请").build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(informationEmployee));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ApplicationResponse result = applicationService.approve(1L, request, 3L);

        assertEquals(ApplicationStatus.EXECUTING, result.getStatus());
        verify(applicationRepository).save(application);
    }

    @Test
    void testApprove_InformationEmployeeAssignedToDifferentApproverIsForbidden() {
        User informationEmployee = createEmployee(3L, "信息部");
        User assignedApprover = createEmployee(4L, "信息部");
        User applicant = createEmployee(1L, "技术部");
        Application application = createApplication(1L, applicant, ApplicationStatus.PENDING,
                assignedApprover, null, null);
        ApproveRequest request = ApproveRequest.builder().approved(true).comment("同意申请").build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(informationEmployee));
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> applicationService.approve(1L, request, 3L));

        assertEquals(403, exception.getCode());
        assertEquals("无权限审批该申请", exception.getMessage());
        verify(applicationRepository, never()).save(any(Application.class));
    }
}
