package com.assetrepair.system.common.util;

import com.assetrepair.system.common.enums.AssetType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class AssetCodeGenerator {

    private static final DateTimeFormatter YM_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");

    /**
     * 生成资产编号：{类型前缀}-{年月}-{三位序号}
     * 例如：PC-202607-001
     *
     * @param assetType 资产类型（使用 AssetType.getCode() 获取前缀）
     * @param sequence  同类型当日序号（从1开始）
     */
    public String generate(AssetType assetType, long sequence) {
        String prefix = assetType.getCode();
        String yearMonth = LocalDate.now().format(YM_FORMATTER);
        String seq = String.format("%03d", sequence);
        return String.format("%s-%s-%s", prefix, yearMonth, seq);
    }

    /**
     * 根据已有的最大序号计算下一个编号
     * @param assetType 资产类型
     * @param maxSequence 当前该类型最大序号（从 Repository 查询获得），如 0 表示尚无记录
     */
    public String generateNext(AssetType assetType, long maxSequence) {
        return generate(assetType, maxSequence + 1);
    }
}
