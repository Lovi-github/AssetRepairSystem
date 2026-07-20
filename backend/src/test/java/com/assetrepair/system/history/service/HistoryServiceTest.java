package com.assetrepair.system.history.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.ChangeType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.history.entity.ChangeHistory;
import com.assetrepair.system.history.repository.ChangeHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

    @Mock
    private ChangeHistoryRepository changeHistoryRepository;

    @InjectMocks
    private HistoryService historyService;

    private Asset asset;
    private User operator;

    @BeforeEach
    void setUp() {
        asset = Asset.builder().id(1L).assetCode("PC-001").build();
        operator = User.builder().id(1L).realName("管理员").role(UserRole.IT_ADMIN)
                .status(UserStatus.ACTIVE).build();
    }

    @Test
    void shouldSaveHistory() {
        when(changeHistoryRepository.save(any(ChangeHistory.class)))
                .thenAnswer(inv -> {
                    ChangeHistory h = inv.getArgument(0);
                    h.setId(1L);
                    return h;
                });

        ChangeHistory result = historyService.saveHistory(
                asset, ChangeType.STOCK_IN, "资产入库：PC-001", operator);

        assertThat(result).isNotNull();
        assertThat(result.getChangeType()).isEqualTo(ChangeType.STOCK_IN);
        assertThat(result.getAsset()).isEqualTo(asset);
        verify(changeHistoryRepository).save(any(ChangeHistory.class));
    }

    @Test
    void shouldGetChangeHistory() {
        ChangeHistory h1 = ChangeHistory.builder()
                .id(1L).asset(asset).changeType(ChangeType.STOCK_IN)
                .changeContent("入库").operator(operator)
                .operationTime(LocalDateTime.now()).build();
        ChangeHistory h2 = ChangeHistory.builder()
                .id(2L).asset(asset).changeType(ChangeType.ASSIGN)
                .changeContent("发放").operator(operator)
                .operationTime(LocalDateTime.now().plusHours(1)).build();

        when(changeHistoryRepository.findByAssetIdOrderByOperationTimeDesc(1L))
                .thenReturn(List.of(h2, h1));

        List<ChangeHistory> result = historyService.getByAssetId(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getChangeType()).isEqualTo(ChangeType.ASSIGN);
        assertThat(result.get(1).getChangeType()).isEqualTo(ChangeType.STOCK_IN);
    }

    @Test
    void shouldReturnEmptyListWhenNoHistory() {
        when(changeHistoryRepository.findByAssetIdOrderByOperationTimeDesc(99L))
                .thenReturn(List.of());

        List<ChangeHistory> result = historyService.getByAssetId(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldSaveHistoryWithDifferentTypes() {
        when(changeHistoryRepository.save(any(ChangeHistory.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ChangeHistory repair = historyService.saveHistory(
                asset, ChangeType.REPAIR, "维修记录", operator);
        ChangeHistory replace = historyService.saveHistory(
                asset, ChangeType.REPLACEMENT, "部件替换", operator);

        assertThat(repair.getChangeType()).isEqualTo(ChangeType.REPAIR);
        assertThat(replace.getChangeType()).isEqualTo(ChangeType.REPLACEMENT);
    }
}
