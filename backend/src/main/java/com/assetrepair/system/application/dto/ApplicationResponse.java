package com.assetrepair.system.application.dto;

import com.assetrepair.system.common.enums.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationResponse {

    private Long id;

    private UserInfo applicant;

    private String brandRequested;

    private String specRequested;

    private String reason;

    private ApplicationStatus status;

    private UserInfo approver;

    private String approveComment;

    private LocalDateTime approveDate;

    private UserInfo itHandler;

    private LocalDateTime executeDate;

    private AssetInfo resultedAsset;

    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserInfo {
        private Long id;
        private String realName;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AssetInfo {
        private Long id;
        private String assetCode;
    }
}
