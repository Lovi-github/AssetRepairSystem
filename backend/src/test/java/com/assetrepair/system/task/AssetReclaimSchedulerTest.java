package com.assetrepair.system.task;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.ChangeType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.history.service.HistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssetReclaimSchedulerTest {

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HistoryService historyService;

    @InjectMocks
    private AssetReclaimScheduler scheduler;

    @BeforeEach
    void setUp() {
        // @Value 在 Mockito 环境中不会被自动注入，手动设置
        ReflectionTestUtils.setField(scheduler, "reclaimDays", 365);
    }

    private User createAdmin() {
        return User.builder()
                .id(1L)
                .username("admin")
                .realName("管理员")
                .role(UserRole.IT_ADMIN)
                .build();
    }

    private Asset createAsset(Long id, String assetCode, AssetStatus status, LocalDate assignDate) {
        return Asset.builder()
                .id(id)
                .assetCode(assetCode)
                .status(status)
                .assignDate(assignDate)
                .build();
    }

    @Test
    void testAssignDateOver365Days_ShouldMarkPendingReclaim() {
        // Arrange
        User admin = createAdmin();
        Asset asset = createAsset(1L, "PC-001", AssetStatus.ASSIGNED,
                LocalDate.now().minusDays(400));

        when(assetRepository.findByStatus(AssetStatus.ASSIGNED)).thenReturn(List.of(asset));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(assetRepository.save(any(Asset.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        scheduler.reclaimOverdueAssets();

        // Assert
        ArgumentCaptor<Asset> captor = ArgumentCaptor.forClass(Asset.class);
        verify(assetRepository).save(captor.capture());
        assertEquals(AssetStatus.PENDING_RECLAIM, captor.getValue().getStatus());
        verify(historyService).saveHistory(eq(asset), eq(ChangeType.SCRAPPED),
                anyString(), eq(admin));
    }

    @Test
    void testAssignDateUnder365Days_ShouldRemainAssigned() {
        // Arrange
        Asset asset = createAsset(1L, "PC-002", AssetStatus.ASSIGNED,
                LocalDate.now().minusDays(30));

        when(assetRepository.findByStatus(AssetStatus.ASSIGNED)).thenReturn(List.of(asset));

        // Act
        scheduler.reclaimOverdueAssets();

        // Assert
        verify(assetRepository, never()).save(any(Asset.class));
        verify(historyService, never()).saveHistory(any(), any(), anyString(), any());
    }

    @Test
    void testNonAssignedStatus_ShouldRemainUnchanged() {
        // Arrange
        when(assetRepository.findByStatus(AssetStatus.ASSIGNED)).thenReturn(List.of());

        // Act
        scheduler.reclaimOverdueAssets();

        // Assert
        verify(assetRepository, never()).save(any(Asset.class));
        verify(historyService, never()).saveHistory(any(), any(), anyString(), any());
    }

    @Test
    void testNullAssignDate_ShouldNotBeReclaimed() {
        // Arrange — ASSIGNED with null assignDate should not be treated as overdue
        Asset asset = createAsset(1L, "PC-004", AssetStatus.ASSIGNED, null);

        when(assetRepository.findByStatus(AssetStatus.ASSIGNED)).thenReturn(List.of(asset));

        // Act
        scheduler.reclaimOverdueAssets();

        // Assert
        verify(assetRepository, never()).save(any(Asset.class));
    }
}
