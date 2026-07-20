package com.assetrepair.system.allocation.controller;

import com.assetrepair.system.allocation.dto.AllocationResponse;
import com.assetrepair.system.allocation.dto.AssignRequest;
import com.assetrepair.system.allocation.dto.ReturnRequest;
import com.assetrepair.system.allocation.service.AllocationService;
import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.config.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/allocations")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationService allocationService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/assign")
    public ApiResponse<AllocationResponse> assign(
            @Valid @RequestBody AssignRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long handlerId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        AllocationResponse result = allocationService.assign(request, handlerId);
        return new ApiResponse<>(200, "资产发放成功", result);
    }

    @PostMapping("/return")
    public ApiResponse<AllocationResponse> returnAsset(
            @Valid @RequestBody ReturnRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long handlerId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        AllocationResponse result = allocationService.returnAsset(request, handlerId);
        return new ApiResponse<>(200, "资产归还成功", result);
    }

    @GetMapping("/pending")
    public ApiResponse<List<AllocationResponse>> getPendingReclaims(
            @RequestHeader("Authorization") String authorization) {
        List<AllocationResponse> result = allocationService.getPendingReclaims();
        return ApiResponse.success(result);
    }

    @PutMapping("/{assetId}/confirm-reclaim")
    public ApiResponse<AllocationResponse> confirmReclaim(
            @PathVariable Long assetId,
            @RequestHeader("Authorization") String authorization) {
        Long handlerId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        AllocationResponse result = allocationService.confirmReclaim(assetId, handlerId);
        return new ApiResponse<>(200, "回收确认成功", result);
    }

    @GetMapping("/history/{assetId}")
    public ApiResponse<List<AllocationResponse>> getHistory(
            @PathVariable Long assetId,
            @RequestHeader("Authorization") String authorization) {
        List<AllocationResponse> result = allocationService.getHistory(assetId);
        return ApiResponse.success(result);
    }
}
