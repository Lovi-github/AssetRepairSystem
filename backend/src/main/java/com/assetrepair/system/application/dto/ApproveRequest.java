package com.assetrepair.system.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApproveRequest {

    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    private String comment;
}
