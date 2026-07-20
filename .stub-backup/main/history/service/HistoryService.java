package com.assetrepair.system.history.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.ChangeType;
import com.assetrepair.system.history.entity.ChangeHistory;
import com.assetrepair.system.history.repository.ChangeHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final ChangeHistoryRepository changeHistoryRepository;

    /**
     * 获取指定资产的变更时间线，按操作时间倒序排列。
     */
    @Transactional(readOnly = true)
    public List<ChangeHistory> getByAssetId(Long assetId) {
        return changeHistoryRepository.findByAssetIdOrderByOperationTimeDesc(assetId);
    }

    /**
     * 保存一条变更记录。
     */
    @Transactional
    public ChangeHistory saveHistory(Asset asset, ChangeType type, String content, User operator) {
        ChangeHistory history = ChangeHistory.builder()
                .asset(asset)
                .changeType(type)
                .changeContent(content)
                .operator(operator)
                .operationTime(LocalDateTime.now())
                .build();
        return changeHistoryRepository.save(history);
    }
}
