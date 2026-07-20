package com.assetrepair.system.allocation.service;

import com.assetrepair.system.allocation.dto.AllocationResponse;
import com.assetrepair.system.allocation.dto.AssignRequest;
import com.assetrepair.system.allocation.dto.ReturnRequest;
import com.assetrepair.system.allocation.entity.AllocationRecord;
import com.assetrepair.system.allocation.repository.AllocationRecordRepository;
import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AllocationType;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.SignStatus;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AllocationServiceTest {

    @Mock
    private AllocationRecordRepository allocationRecordRepository;

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AllocationService allocationService;

    private User createHandler() {
        return User.builder()
                .id(1L)
                .username("admin")
                .realName("管理员")
                .role(UserRole.IT_ADMIN)
                .department("IT部")
                .status(UserStatus.ACTIVE)
                .build();
    }

    private User createEmployee() {
        return User.builder()
                .id(2L)
                .username("employee")
                .realName("员工A")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .build();
    }

    private Asset createAsset(Long id, AssetStatus status, User currentUser) {
        return Asset.builder()
                .id(id)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(status)
                .currentUser(currentUser)
                .registeredBy(createHandler())
                .registeredDate(LocalDate.now())
                .build();
    }

    @Test
    void testAssign_Success() {
        User handler = createHandler();
        User employee = createEmployee();
        Asset inStock = createAsset(1L, AssetStatus.IN_STOCK, null);

        AssignRequest request = AssignRequest.builder()
                .assetId(1L)
                .userId(2L)
                .assignDate(LocalDate.of(2026, 7, 20))
                .signImage("http://example.com/sign.png")
                .build();

        when(assetRepository.findById(1L)).thenReturn(Optional.of(inStock));
        when(userRepository.findById(2L)).thenReturn(Optional.of(employee));
        when(userRepository.findById(1L)).thenReturn(Optional.of(handler));

        AllocationRecord savedRecord = AllocationRecord.builder()
                .id(1L)
                .asset(inStock)
                .user(employee)
                .type(AllocationType.ASSIGN)
                .operationDate(request.getAssignDate())
                .signImage(request.getSignImage())
                .handler(handler)
                .build();
        when(allocationRecordRepository.save(any(AllocationRecord.class))).thenReturn(savedRecord);

        AllocationResponse result = allocationService.assign(request, 1L);

        assertNotNull(result);
        assertEquals(AllocationType.ASSIGN, result.getType());
        assertEquals(AssetStatus.ASSIGNED, inStock.getStatus());
        assertEquals(SignStatus.SIGNED, inStock.getSignStatus());
        assertEquals(employee, inStock.getCurrentUser());

        verify(assetRepository).save(inStock);
        verify(allocationRecordRepository).save(any(AllocationRecord.class));
    }

    @Test
    void testAssign_NonInStock_ThrowsException() {
        Asset assigned = createAsset(1L, AssetStatus.ASSIGNED, createEmployee());

        AssignRequest request = AssignRequest.builder()
                .assetId(1L)
                .userId(2L)
                .assignDate(LocalDate.now())
                .build();

        when(assetRepository.findById(1L)).thenReturn(Optional.of(assigned));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> allocationService.assign(request, 1L));
        assertEquals("资产状态不正确，仅可在库资产可发放", exception.getMessage());
        verify(assetRepository, never()).save(any(Asset.class));
        verify(allocationRecordRepository, never()).save(any(AllocationRecord.class));
    }

    @Test
    void testReturn_Success() {
        User handler = createHandler();
        User employee = createEmployee();
        Asset assigned = createAsset(1L, AssetStatus.ASSIGNED, employee);

        ReturnRequest request = ReturnRequest.builder()
                .assetId(1L)
                .returnDate(LocalDate.of(2026, 7, 20))
                .remark("归还测试")
                .build();

        when(assetRepository.findById(1L)).thenReturn(Optional.of(assigned));
        when(userRepository.findById(1L)).thenReturn(Optional.of(handler));

        AllocationRecord savedRecord = AllocationRecord.builder()
                .id(2L)
                .asset(assigned)
                .user(employee)
                .type(AllocationType.RETURN)
                .operationDate(request.getReturnDate())
                .remark(request.getRemark())
                .handler(handler)
                .build();
        when(allocationRecordRepository.save(any(AllocationRecord.class))).thenReturn(savedRecord);

        AllocationResponse result = allocationService.returnAsset(request, 1L);

        assertNotNull(result);
        assertEquals(AllocationType.RETURN, result.getType());
        assertEquals(AssetStatus.IN_STOCK, assigned.getStatus());
        assertNull(assigned.getSignStatus());
        assertNull(assigned.getCurrentUser());

        verify(assetRepository).save(assigned);
        verify(allocationRecordRepository).save(any(AllocationRecord.class));
    }

    @Test
    void testReturn_NonAssigned_ThrowsException() {
        Asset inStock = createAsset(1L, AssetStatus.IN_STOCK, null);

        ReturnRequest request = ReturnRequest.builder()
                .assetId(1L)
                .returnDate(LocalDate.now())
                .build();

        when(assetRepository.findById(1L)).thenReturn(Optional.of(inStock));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> allocationService.returnAsset(request, 1L));
        assertEquals("资产状态不正确，仅已领用资产可归还", exception.getMessage());
        verify(assetRepository, never()).save(any(Asset.class));
        verify(allocationRecordRepository, never()).save(any(AllocationRecord.class));
    }

    @Test
    void testGetPendingReclaims() {
        User employee = createEmployee();
        Asset pending1 = createAsset(1L, AssetStatus.PENDING_RECLAIM, employee);
        Asset pending2 = Asset.builder()
                .id(2L)
                .assetCode("PC-202607-002")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7090")
                .status(AssetStatus.PENDING_RECLAIM)
                .currentUser(employee)
                .registeredBy(createHandler())
                .registeredDate(LocalDate.now())
                .build();

        when(assetRepository.findByStatus(AssetStatus.PENDING_RECLAIM))
                .thenReturn(List.of(pending1, pending2));

        List<AllocationResponse> result = allocationService.getPendingReclaims();

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.getType() == AllocationType.RECLAIM));
    }

    @Test
    void testConfirmReclaim_Success() {
        User handler = createHandler();
        User employee = createEmployee();
        Asset pending = createAsset(1L, AssetStatus.PENDING_RECLAIM, employee);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(pending));
        when(userRepository.findById(1L)).thenReturn(Optional.of(handler));

        AllocationRecord savedRecord = AllocationRecord.builder()
                .id(3L)
                .asset(pending)
                .user(employee)
                .type(AllocationType.RECLAIM)
                .operationDate(LocalDate.now())
                .handler(handler)
                .build();
        when(allocationRecordRepository.save(any(AllocationRecord.class))).thenReturn(savedRecord);

        AllocationResponse result = allocationService.confirmReclaim(1L, 1L);

        assertNotNull(result);
        assertEquals(AllocationType.RECLAIM, result.getType());
        assertEquals(AssetStatus.IN_STOCK, pending.getStatus());
        assertNull(pending.getCurrentUser());

        verify(assetRepository).save(pending);
        verify(allocationRecordRepository).save(any(AllocationRecord.class));
    }

    @Test
    void testConfirmReclaim_NonPending_ThrowsException() {
        Asset inStock = createAsset(1L, AssetStatus.IN_STOCK, null);

        when(assetRepository.findById(1L)).thenReturn(Optional.of(inStock));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> allocationService.confirmReclaim(1L, 1L));
        assertEquals("资产状态不正确，仅待回收资产可确认回收", exception.getMessage());
        verify(assetRepository, never()).save(any(Asset.class));
        verify(allocationRecordRepository, never()).save(any(AllocationRecord.class));
    }

    @Test
    void testGetHistory() {
        User handler = createHandler();
        User employee = createEmployee();
        Asset asset = createAsset(1L, AssetStatus.IN_STOCK, null);

        AllocationRecord record1 = AllocationRecord.builder()
                .id(1L)
                .asset(asset)
                .user(employee)
                .type(AllocationType.ASSIGN)
                .operationDate(LocalDate.of(2026, 7, 1))
                .handler(handler)
                .build();

        AllocationRecord record2 = AllocationRecord.builder()
                .id(2L)
                .asset(asset)
                .user(employee)
                .type(AllocationType.RETURN)
                .operationDate(LocalDate.of(2026, 7, 15))
                .handler(handler)
                .build();

        when(allocationRecordRepository.findByAssetIdOrderByOperationDateDesc(1L))
                .thenReturn(List.of(record2, record1));

        List<AllocationResponse> history = allocationService.getHistory(1L);

        assertEquals(2, history.size());
        assertEquals(AllocationType.RETURN, history.get(0).getType());
        assertEquals(AllocationType.ASSIGN, history.get(1).getType());
    }
}
