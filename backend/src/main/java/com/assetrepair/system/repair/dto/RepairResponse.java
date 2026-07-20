package com.assetrepair.system.repair.dto;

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
public class RepairResponse {

    private Long id;

    private AssetInfo asset;

    private String faultDescription;

    private String repairContent;

    private String replacedParts;

    private String repairPerson;

    private LocalDate repairDate;

    private String repairResult;

    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AssetInfo {
        private Long id;
        private String assetCode;
    }
}
