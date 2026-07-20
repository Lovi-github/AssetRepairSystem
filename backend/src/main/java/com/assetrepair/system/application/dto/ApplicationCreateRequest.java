package com.assetrepair.system.application.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationCreateRequest {

    @NotBlank(message = "申请品牌不能为空")
    private String brandRequested;

    @NotBlank(message = "申请规格不能为空")
    private String specRequested;

    private String reason;

    /** 审批人ID：普通员工选本部门领导，部门领导选IT管理员，IT管理员可不填（自动通过） */
    private Long approverId;
}
