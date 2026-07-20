package com.assetrepair.system.asset.dto;

import com.assetrepair.system.common.enums.AssetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetCreateRequest {

    @NotNull(message = "资产类型不能为空")
    private AssetType assetType;

    @NotBlank(message = "品牌不能为空")
    private String brand;

    @NotBlank(message = "型号不能为空")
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
