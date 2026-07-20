package com.assetrepair.system.inventory.controller;

import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.InventorySource;
import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.inventory.dto.InventoryCreateRequest;
import com.assetrepair.system.inventory.dto.InventoryResponse;
import com.assetrepair.system.inventory.dto.InventoryUpdateRequest;
import com.assetrepair.system.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping
    public ApiResponse<Page<InventoryResponse>> list(
            @RequestParam(required = false) ComponentType componentType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) InventorySource source,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        Pageable pageable = buildPageable(page, size, sort);
        Page<InventoryResponse> result = inventoryService.list(
                componentType, keyword, source, pageable);
        return ApiResponse.success(result);
    }

    @PostMapping
    public ApiResponse<InventoryResponse> create(
            @Valid @RequestBody InventoryCreateRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        InventoryResponse result = inventoryService.create(request, userId);
        return new ApiResponse<>(200, "入库成功", result);
    }

    @PutMapping("/{id}")
    public ApiResponse<InventoryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody InventoryUpdateRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        InventoryResponse result = inventoryService.update(id, request);
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}/transactions")
    public ApiResponse<InventoryResponse> getTransactions(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        InventoryResponse result = inventoryService.getTransactions(id);
        return ApiResponse.success(result);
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
