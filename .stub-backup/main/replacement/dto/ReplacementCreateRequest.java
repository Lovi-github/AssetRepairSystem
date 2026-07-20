package com.assetrepair.system.replacement.dto;

import com.assetrepair.system.common.enums.DisposalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplacementCreateRequest {

    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    @NotBlank(message = "旧部件名称不能为空")
    private String oldComponent;

    @NotBlank(message = "新部件名称不能为空")
    private String newComponent;

    @NotNull(message = "处置方式不能为空")
    private DisposalType disposal;

    private String remark;
}
