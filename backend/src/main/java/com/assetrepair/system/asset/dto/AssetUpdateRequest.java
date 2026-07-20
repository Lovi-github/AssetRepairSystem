package com.assetrepair.system.asset.dto;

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
public class AssetUpdateRequest {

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

    private String remark;
}
