package com.assetrepair.system.history.controller;

import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.history.entity.ChangeHistory;
import com.assetrepair.system.history.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    /**
     * 获取指定资产的变更时间线。
     * 无需鉴权（由 SecurityConfig 统一控制，仅登录用户可访问）。
     */
    @GetMapping("/{assetId}")
    public ApiResponse<List<ChangeHistory>> getByAssetId(@PathVariable Long assetId) {
        List<ChangeHistory> histories = historyService.getByAssetId(assetId);
        return ApiResponse.success(histories);
    }
}
