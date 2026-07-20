package com.assetrepair.system.repair.controller;

import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.repair.dto.RepairCreateRequest;
import com.assetrepair.system.repair.dto.RepairResponse;
import com.assetrepair.system.repair.service.RepairService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/repairs")
@RequiredArgsConstructor
public class RepairController {

    private final RepairService repairService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping
    public ApiResponse<RepairResponse> create(
            @Valid @RequestBody RepairCreateRequest request,
            @RequestHeader("Authorization") String authorization) {
        jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        RepairResponse result = repairService.create(request);
        return new ApiResponse<>(200, "维修记录创建成功", result);
    }

    @GetMapping("/list")
    public ApiResponse<Page<RepairResponse>> list(
            @RequestParam(required = false) String assetCode,
            @RequestParam(required = false) String repairPerson,
            @RequestParam(required = false) LocalDate repairDateStart,
            @RequestParam(required = false) LocalDate repairDateEnd,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "repairDate,desc") String sort,
            @RequestHeader("Authorization") String authorization) {
        jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        Pageable pageable = buildPageable(page, size, sort);
        Page<RepairResponse> result = repairService.list(
                assetCode, repairPerson, repairDateStart, repairDateEnd, pageable);
        return ApiResponse.success(result);
    }

    @GetMapping("/{assetId}")
    public ApiResponse<List<RepairResponse>> getByAssetId(
            @PathVariable Long assetId,
            @RequestHeader("Authorization") String authorization) {
        jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        List<RepairResponse> result = repairService.getByAssetId(assetId);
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
