package com.assetrepair.system.application.controller;

import com.assetrepair.system.application.dto.*;
import com.assetrepair.system.application.service.ApplicationService;
import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.config.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping
    public ApiResponse<ApplicationResponse> create(
            @Valid @RequestBody ApplicationCreateRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        ApplicationResponse result = applicationService.create(request, userId);
        return new ApiResponse<>(200, "申请提交成功", result);
    }

    @GetMapping("/my")
    public ApiResponse<Page<ApplicationResponse>> getMyApplications(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ApplicationResponse> result = applicationService.getMyApplications(userId, status, pageable);
        return ApiResponse.success(result);
    }

    @GetMapping("/pending")
    public ApiResponse<Page<ApplicationResponse>> getPendingByDept(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ApplicationResponse> result = applicationService.getPendingByDept(userId, pageable);
        return ApiResponse.success(result);
    }

    @PutMapping("/{id}/approve")
    public ApiResponse<ApplicationResponse> approve(
            @PathVariable Long id,
            @Valid @RequestBody ApproveRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        ApplicationResponse result = applicationService.approve(id, request, userId);
        return ApiResponse.success(result);
    }

    @PutMapping("/{id}/execute")
    public ApiResponse<ApplicationResponse> execute(
            @PathVariable Long id,
            @Valid @RequestBody ExecuteRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        ApplicationResponse result = applicationService.execute(id, request, userId);
        return ApiResponse.success(result);
    }
}
