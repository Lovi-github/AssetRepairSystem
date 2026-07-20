package com.assetrepair.system.asset.controller;

import com.assetrepair.system.asset.dto.*;
import com.assetrepair.system.asset.service.AssetService;
import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.config.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping
    public ApiResponse<Page<AssetListResponse>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) AssetType assetType,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Boolean warrantyExpiring,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        Pageable pageable = buildPageable(page, size, sort);
        Page<AssetListResponse> result = assetService.list(
                keyword, assetType, status, department, warrantyExpiring, pageable, userId);
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<AssetDetailResponse> getById(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        AssetDetailResponse result = assetService.getById(id, userId);
        return ApiResponse.success(result);
    }

    @PostMapping
    public ApiResponse<AssetListResponse> create(
            @Valid @RequestBody AssetCreateRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        AssetListResponse result = assetService.create(request, userId);
        return new ApiResponse<>(200, "资产入库成功", result);
    }

    @PutMapping("/{id}")
    public ApiResponse<AssetDetailResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AssetUpdateRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        AssetDetailResponse result = assetService.update(id, request, userId);
        return ApiResponse.success(result);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        assetService.delete(id, userId);
        return new ApiResponse<>(200, "删除成功", null);
    }

    private Pageable buildPageable(int page, int size, String sort) {
        String[] sortParams = sort.split(",");
        String property = sortParams[0];
        Sort.Direction direction = sortParams.length > 1
                && "asc".equalsIgnoreCase(sortParams[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, property));
    }
}
