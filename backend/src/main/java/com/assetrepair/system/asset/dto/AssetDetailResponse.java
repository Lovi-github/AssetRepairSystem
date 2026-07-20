package com.assetrepair.system.asset.dto;

import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.SignStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetDetailResponse {

    private Long id;
    private String assetCode;
    private AssetType assetType;
    private String brand;
    private String model;
    private LocalDate productionDate;
    private LocalDate warrantyEndDate;
    private String specCpu;
    private String specMemory;
    private String specDisk;
    private String specMotherboard;
    private String specGpu;
    private String department;
    private CurrentUserInfo currentUser;
    private LocalDate assignDate;
    private AssetStatus status;
    private SignStatus signStatus;
    private String signImage;
    private RegisteredByInfo registeredBy;
    private LocalDate registeredDate;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Object> repairRecords;
    private List<Object> changeHistories;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CurrentUserInfo {
        private Long id;
        private String realName;
        private String department;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisteredByInfo {
        private Long id;
        private String realName;
    }
}
