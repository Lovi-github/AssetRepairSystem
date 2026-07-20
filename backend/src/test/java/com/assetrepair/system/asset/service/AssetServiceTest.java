package com.assetrepair.system.asset.service;

import com.assetrepair.system.asset.dto.*;
import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.util.AssetCodeGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AssetCodeGenerator assetCodeGenerator;

    @InjectMocks
    private AssetService assetService;

    private User createITAdmin() {
        return User.builder()
                .id(1L)
                .username("admin")
                .realName("管理员")
                .role(UserRole.IT_ADMIN)
                .department("IT部")
                .status(com.assetrepair.system.common.enums.UserStatus.ACTIVE)
                .build();
    }

    private User createEmployee() {
        return User.builder()
                .id(2L)
                .username("employee")
                .realName("员工A")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(com.assetrepair.system.common.enums.UserStatus.ACTIVE)
                .build();
    }

    private Asset createAsset(Long id, String assetCode, AssetType assetType,
                              AssetStatus status, User currentUser, User registeredBy) {
        return Asset.builder()
                .id(id)
                .assetCode(assetCode)
                .assetType(assetType)
                .brand("Dell")
                .model("OptiPlex 7080")
                .specCpu("i7-10700")
                .specMemory("16GB")
                .specDisk("512GB SSD")
                .department("技术部")
                .currentUser(currentUser)
                .status(status)
                .registeredBy(registeredBy)
                .registeredDate(LocalDate.now())
                .build();
    }

    @Test
    void testCreateAsset_Success() {
        // Arrange
        User admin = createITAdmin();
        AssetCreateRequest request = AssetCreateRequest.builder()
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .specCpu("i7-10700")
                .specMemory("16GB")
                .specDisk("512GB SSD")
                .department("技术部")
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(assetRepository.countByAssetCodeStartingWith("PC-")).thenReturn(5L);
        when(assetCodeGenerator.generateNext(AssetType.DESKTOP, 5L)).thenReturn("PC-202607-006");

        Asset savedAsset = createAsset(1L, "PC-202607-006", AssetType.DESKTOP,
                AssetStatus.IN_STOCK, null, admin);
        when(assetRepository.save(any(Asset.class))).thenReturn(savedAsset);

        // Act
        AssetListResponse result = assetService.create(request, 1L);

        // Assert
        assertNotNull(result);
        assertEquals("PC-202607-006", result.getAssetCode());
        assertEquals(AssetType.DESKTOP, result.getAssetType());
        assertEquals("Dell", result.getBrand());
        assertEquals(AssetStatus.IN_STOCK, result.getStatus());

        verify(assetRepository).save(any(Asset.class));
        verify(assetCodeGenerator).generateNext(AssetType.DESKTOP, 5L);
    }

    @Test
    void testCreateAsset_NonAdmin_ThrowsException() {
        // Arrange
        User employee = createEmployee();
        AssetCreateRequest request = AssetCreateRequest.builder()
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> assetService.create(request, 2L));
        assertEquals(403, exception.getCode());
        assertEquals("无权限执行此操作", exception.getMessage());
        verify(assetRepository, never()).save(any(Asset.class));
    }

    @Test
    void testList_EmployeeSeesOnlyOwnAssets() {
        // Arrange
        User employee = createEmployee();
        Pageable pageable = PageRequest.of(0, 10);

        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));

        Asset assignedAsset = createAsset(1L, "PC-202607-001", AssetType.DESKTOP,
                AssetStatus.ASSIGNED, employee, createITAdmin());
        Page<Asset> assetPage = new PageImpl<>(List.of(assignedAsset));
        when(assetRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(assetPage);

        // Act
        Page<AssetListResponse> result = assetService.list(
                null, null, null, null, false, pageable, 2L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("员工A", result.getContent().get(0).getCurrentUserName());
        assertEquals("PC-202607-001", result.getContent().get(0).getAssetCode());
    }

    @Test
    void testGetById_AssetNotFound() {
        // Arrange
        when(assetRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> assetService.getById(999L, 1L));
        assertEquals(400, exception.getCode());
        assertEquals("资产不存在", exception.getMessage());
    }

    @Test
    void testGetById_Unauthorized_ThrowsException() {
        // Arrange
        User employee = createEmployee();
        User otherEmployee = User.builder()
                .id(3L)
                .username("other")
                .realName("其他员工")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(com.assetrepair.system.common.enums.UserStatus.ACTIVE)
                .build();

        User admin = createITAdmin();
        Asset asset = createAsset(1L, "PC-202607-001", AssetType.DESKTOP,
                AssetStatus.ASSIGNED, otherEmployee, admin);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> assetService.getById(1L, 2L));
        assertEquals(403, exception.getCode());
        assertEquals("无权查看该资产", exception.getMessage());
    }

    @Test
    void testDelete_AssignedAsset_ThrowsException() {
        // Arrange
        User admin = createITAdmin();
        Asset assignedAsset = createAsset(1L, "PC-202607-001", AssetType.DESKTOP,
                AssetStatus.ASSIGNED, createEmployee(), admin);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(assetRepository.findById(1L)).thenReturn(Optional.of(assignedAsset));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> assetService.delete(1L, 1L));
        assertEquals(400, exception.getCode());
        assertEquals("资产已领用，无法删除", exception.getMessage());
        verify(assetRepository, never()).delete(any(Asset.class));
    }

    @Test
    void testUpdate_Success() {
        // Arrange
        User admin = createITAdmin();
        Asset existingAsset = createAsset(1L, "PC-202607-001", AssetType.DESKTOP,
                AssetStatus.IN_STOCK, null, admin);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(assetRepository.findById(1L)).thenReturn(Optional.of(existingAsset));

        AssetUpdateRequest request = AssetUpdateRequest.builder()
                .brand("HP")
                .model("EliteDesk 800")
                .specMemory("32GB")
                .build();

        when(assetRepository.save(any(Asset.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        AssetDetailResponse result = assetService.update(1L, request, 1L);

        // Assert
        assertNotNull(result);
        assertEquals("HP", result.getBrand());
        assertEquals("EliteDesk 800", result.getModel());
        // Fields not in update request should remain unchanged
        assertEquals("i7-10700", result.getSpecCpu());
        assertEquals("32GB", result.getSpecMemory());

        verify(assetRepository).save(any(Asset.class));
    }

    @Test
    void testDelete_InStock_Success() {
        // Arrange
        User admin = createITAdmin();
        Asset inStockAsset = createAsset(1L, "PC-202607-001", AssetType.DESKTOP,
                AssetStatus.IN_STOCK, null, admin);

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(assetRepository.findById(1L)).thenReturn(Optional.of(inStockAsset));

        // Act
        assetService.delete(1L, 1L);

        // Assert
        verify(assetRepository).delete(inStockAsset);
    }
}
