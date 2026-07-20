package com.assetrepair.system.asset.dto;

import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetListResponse {

    private Long id;
    private String assetCode;
    private AssetType assetType;
    private String brand;
    private String model;
    private String specCpu;
    private String specMemory;
    private String specDisk;
    private String currentUserName;
    private String department;
    private LocalDate assignDate;
    private AssetStatus status;
    private String registeredByName;
    private LocalDate registeredDate;
    private LocalDate warrantyEndDate;
}
