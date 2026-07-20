package com.assetrepair.system.replacement.controller;

import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.replacement.dto.ReplacementCreateRequest;
import com.assetrepair.system.replacement.dto.ReplacementResponse;
import com.assetrepair.system.replacement.service.ReplacementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/replacements")
@RequiredArgsConstructor
public class ReplacementController {

    private final ReplacementService replacementService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping
    public ApiResponse<ReplacementResponse> create(
            @Valid @RequestBody ReplacementCreateRequest request,
            @RequestHeader("Authorization") String authorization) {
        Long userId = jwtTokenProvider.getUserIdFromToken(authorization.substring(7));
        ReplacementResponse response = replacementService.create(request, userId);
        return new ApiResponse<>(200, "替换记录创建成功", response);
    }

    @GetMapping("/{assetId}")
    public ApiResponse<List<ReplacementResponse>> getByAssetId(
            @PathVariable Long assetId) {
        List<ReplacementResponse> list = replacementService.getByAssetId(assetId);
        return ApiResponse.success(list);
    }
}
