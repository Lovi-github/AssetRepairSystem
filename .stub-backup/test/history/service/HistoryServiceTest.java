package com.assetrepair.system.history.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.ChangeType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.history.entity.ChangeHistory;
import com.assetrepair.system.history.repository.ChangeHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    @Mock
    private ChangeHistoryRepository changeHistoryRepository;

    @InjectMocks
    private HistoryService historyService;

    private User createOperator() {
        return User.builder()
                .id(1L)
                .username("admin")
                .realName("管理员")
                .role(UserRole.IT_ADMIN)
                .department("IT部")
                .status(UserStatus.ACTIVE)
                .build();
    }

    private Asset createAsset() {
        return Asset.builder()
                .id(1L)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredDate(LocalDate.now())
                .build();
    }

    private ChangeHistory createHistory(Long id, Asset asset, ChangeType type, String content,
                                        User operator, LocalDateTime time) {
        return ChangeHistory.builder()
                .id(id)
                .asset(asset)
                .changeType(type)
                .changeContent(content)
                .operator(operator)
                .operationTime(time)
                .build();
    }

    @Test
    void testSaveHistory_Success() {
        Asset asset = createAsset();
        User operator = createOperator();
        String content = "资产入库：PC-202607-001 (Dell OptiPlex 7080)";
        LocalDateTime now = LocalDateTime.now();

        ChangeHistory savedHistory = createHistory(1L, asset, ChangeType.STOCK_IN, content, operator, now);
        when(changeHistoryRepository.save(any(ChangeHistory.class))).thenReturn(savedHistory);

        ChangeHistory result = historyService.saveHistory(asset, ChangeType.STOCK_IN, content, operator);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(ChangeType.STOCK_IN, result.getChangeType());
        assertEquals(content, result.getChangeContent());
        assertEquals(asset.getId(), result.getAsset().getId());
        assertEquals(operator.getId(), result.getOperator().getId());

        ArgumentCaptor<ChangeHistory> captor = ArgumentCaptor.forClass(ChangeHistory.class);
        verify(changeHistoryRepository).save(captor.capture());

        ChangeHistory captured = captor.getValue();
        assertEquals(ChangeType.STOCK_IN, captured.getChangeType());
        assertEquals(content, captured.getChangeContent());
        assertEquals(asset, captured.getAsset());
        assertEquals(operator, captured.getOperator());
        assertNotNull(captured.getOperationTime());
    }

    @Test
    void testGetByAssetId_ReturnsHistoriesOrderedByTime() {
        Asset asset = createAsset();
        User operator = createOperator();

        ChangeHistory h1 = createHistory(1L, asset, ChangeType.STOCK_IN,
                "资产入库", operator, LocalDateTime.now().minusDays(2));
        ChangeHistory h2 = createHistory(2L, asset, ChangeType.ASSIGN,
                "资产发放", operator, LocalDateTime.now().minusDays(1));
        ChangeHistory h3 = createHistory(3L, asset, ChangeType.INFO_UPDATE,
                "信息更新", operator, LocalDateTime.now());

        List<ChangeHistory> expectedList = List.of(h3, h2, h1);
        when(changeHistoryRepository.findByAssetIdOrderByOperationTimeDesc(1L))
                .thenReturn(expectedList);

        List<ChangeHistory> result = historyService.getByAssetId(1L);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(3L, result.get(0).getId());
        assertEquals(ChangeType.INFO_UPDATE, result.get(0).getChangeType());
        assertEquals(2L, result.get(1).getId());
        assertEquals(ChangeType.ASSIGN, result.get(1).getChangeType());
        assertEquals(1L, result.get(2).getId());
        assertEquals(ChangeType.STOCK_IN, result.get(2).getChangeType());

        verify(changeHistoryRepository).findByAssetIdOrderByOperationTimeDesc(1L);
    }

    @Test
    void testGetByAssetId_NoHistories_ReturnsEmptyList() {
        when(changeHistoryRepository.findByAssetIdOrderByOperationTimeDesc(999L))
                .thenReturn(List.of());

        List<ChangeHistory> result = historyService.getByAssetId(999L);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(changeHistoryRepository).findByAssetIdOrderByOperationTimeDesc(999L);
    }

    @Test
    void testSaveHistory_DifferentChangeTypes() {
        Asset asset = createAsset();
        User operator = createOperator();

        ChangeHistory stockIn = createHistory(1L, asset, ChangeType.STOCK_IN,
                "资产入库", operator, LocalDateTime.now());
        when(changeHistoryRepository.save(any(ChangeHistory.class)))
                .thenReturn(stockIn);

        ChangeHistory result = historyService.saveHistory(asset, ChangeType.STOCK_IN,
                "资产入库", operator);
        assertEquals(ChangeType.STOCK_IN, result.getChangeType());

        ChangeHistory assign = createHistory(2L, asset, ChangeType.ASSIGN,
                "资产发放", operator, LocalDateTime.now());
        when(changeHistoryRepository.save(any(ChangeHistory.class)))
                .thenReturn(assign);

        ChangeHistory result2 = historyService.saveHistory(asset, ChangeType.ASSIGN,
                "资产发放", operator);
        assertEquals(ChangeType.ASSIGN, result2.getChangeType());

        verify(changeHistoryRepository, times(2)).save(any(ChangeHistory.class));
    }
}
