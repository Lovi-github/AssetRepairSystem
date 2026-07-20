package com.assetrepair.system.allocation.dto;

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
public class AssignRequest {

    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "发放日期不能为空")
    private LocalDate assignDate;

    private String signImage;
}
