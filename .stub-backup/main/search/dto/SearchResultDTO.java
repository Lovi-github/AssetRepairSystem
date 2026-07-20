package com.assetrepair.system.search.dto;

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
public class SearchResultDTO {

    private Long id;
    private String assetCode;
    private AssetType assetType;
    private String brand;
    private String model;
    private String specCpu;
    private String specMemory;
    private String specDisk;
    private String department;
    private String currentUserName;
    private AssetStatus status;
    private LocalDate registeredDate;
    private LocalDate warrantyEndDate;
}
