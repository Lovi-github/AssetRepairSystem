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
public class ReturnRequest {

    @NotNull(message = "资产ID不能为空")
    private Long assetId;

    @NotNull(message = "归还日期不能为空")
    private LocalDate returnDate;

    private String remark;
}
