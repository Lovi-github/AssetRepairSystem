package com.assetrepair.system.search.controller;

import com.assetrepair.system.common.ApiResponse;
import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.search.dto.SearchResultDTO;
import com.assetrepair.system.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/assets")
    public ApiResponse<Page<SearchResultDTO>> searchAssets(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate minWarranty,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate registeredEnd,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "registeredDate,desc") String sort,
            @RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        Long userId = jwtTokenProvider.getUserIdFromToken(token);
        String userRole = jwtTokenProvider.getRoleFromToken(token);
        Pageable pageable = buildPageable(page, size, sort);
        Page<SearchResultDTO> result = searchService.searchAssets(
                keyword, minWarranty, registeredStart, registeredEnd, pageable, userId, userRole);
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
