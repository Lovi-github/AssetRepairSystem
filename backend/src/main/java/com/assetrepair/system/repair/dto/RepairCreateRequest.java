package com.assetrepair.system.repair.dto;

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
public class RepairCreateRequest {

    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    @NotBlank(message = "故障描述不能为空")
    private String faultDescription;

    @NotBlank(message = "维修内容不能为空")
    private String repairContent;

    private String replacedParts;

    @NotBlank(message = "维修人员不能为空")
    private String repairPerson;

    @NotNull(message = "维修日期不能为空")
    private LocalDate repairDate;

    @NotBlank(message = "维修结果不能为空")
    private String repairResult;
}
