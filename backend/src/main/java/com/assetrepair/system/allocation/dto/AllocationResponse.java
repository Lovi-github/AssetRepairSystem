package com.assetrepair.system.allocation.dto;

import com.assetrepair.system.common.enums.AllocationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllocationResponse {

    private Long id;

    private AssetInfo asset;

    private UserInfo user;

    private AllocationType type;

    private LocalDate operationDate;

    private String signImage;

    private UserInfo handler;

    private String remark;

    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AssetInfo {
        private Long id;
        private String assetCode;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserInfo {
        private Long id;
        private String realName;
    }
}
