package com.assetrepair.system.auth.controller;

import com.assetrepair.system.auth.dto.*;
import com.assetrepair.system.auth.service.AuthService;
import com.assetrepair.system.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = authService.register(request);
        return ApiResponse.success(response);
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/me")
    public ApiResponse<UserInfo> getCurrentUser() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        UserInfo userInfo = authService.getCurrentUser(userId);
        return ApiResponse.success(userInfo);
    }

    @PostMapping("/resign")
    public ApiResponse<Integer> resign() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        int count = authService.resign(userId);
        return ApiResponse.success(count);
    }

    /** 远程搜索用户（按用户名或真实姓名模糊匹配），keyword 为空时返回所有活跃用户 */
    @GetMapping("/users/search")
    public ApiResponse<List<UserInfo>> searchUsers(@RequestParam(required = false) String keyword) {
        List<UserInfo> users = authService.searchUsers(keyword);
        return ApiResponse.success(users);
    }

    /** 获取所有活跃用户 */
    @GetMapping("/users/active")
    public ApiResponse<List<UserInfo>> getActiveUsers() {
        List<UserInfo> users = authService.getActiveUsers();
        return ApiResponse.success(users);
    }
}
