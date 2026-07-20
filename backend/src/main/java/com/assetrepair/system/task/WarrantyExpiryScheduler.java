package com.assetrepair.system.task;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.common.enums.AssetStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * B-063: 保修到期提醒 — 每日早上9点扫描非 SCRAPPED 资产，
 * 若 warrantyEndDate 在30天以内则输出警告日志。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WarrantyExpiryScheduler {

    private final AssetRepository assetRepository;

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkWarrantyExpiry() {
        LocalDate now = LocalDate.now();
        LocalDate thirtyDaysLater = now.plusDays(30);

        List<Asset> allAssets = assetRepository.findAll();

        for (Asset asset : allAssets) {
            if (asset.getStatus() == AssetStatus.SCRAPPED) {
                continue;
            }
            if (asset.getWarrantyEndDate() == null) {
                continue;
            }
            // 保修到期日在 [now, now+30] 区间内
            if (!asset.getWarrantyEndDate().isBefore(now)
                    && !asset.getWarrantyEndDate().isAfter(thirtyDaysLater)) {
                log.warn("资产{}保修即将到期: {}", asset.getAssetCode(), asset.getWarrantyEndDate());
            }
        }
    }
}
