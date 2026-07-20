package com.assetrepair.system.inventory.dto;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryUpdateRequest {

    private String brand;

    private String model;

    private String spec;

    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;

    private String remark;
}
