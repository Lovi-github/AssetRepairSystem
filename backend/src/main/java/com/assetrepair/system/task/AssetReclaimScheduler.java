package com.assetrepair.system.task;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.ChangeType;
import com.assetrepair.system.history.service.HistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * B-062: 长期出差自动回收 — 每日凌晨2点扫描 ASSIGNED 资产，
 * 若 assignDate 距今超过配置天数（默认365）则标记为 PENDING_RECLAIM。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AssetReclaimScheduler {

    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final HistoryService historyService;

    @Value("${app.task.reclaim-days:365}")
    private int reclaimDays;

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void reclaimOverdueAssets() {
        LocalDate thresholdDate = LocalDate.now().minusDays(reclaimDays);

        List<Asset> assignedAssets = assetRepository.findByStatus(AssetStatus.ASSIGNED);

        List<Asset> overdueAssets = assignedAssets.stream()
                .filter(asset -> asset.getAssignDate() != null
                        && asset.getAssignDate().isBefore(thresholdDate))
                .toList();

        if (overdueAssets.isEmpty()) {
            log.info("未发现需要回收的资产");
            return;
        }

        log.info("发现{}台资产需回收", overdueAssets.size());

        // 查找系统操作员用于记录变更历史（不会因找不到而中断回收）
        User operator = userRepository.findByUsername("admin").orElse(null);

        for (Asset asset : overdueAssets) {
            asset.setStatus(AssetStatus.PENDING_RECLAIM);
            assetRepository.save(asset);

            if (operator != null) {
                historyService.saveHistory(asset, ChangeType.SCRAPPED,
                        "自动回收: 资产领用超过" + reclaimDays + "天未归还", operator);
            }
        }
    }
}
