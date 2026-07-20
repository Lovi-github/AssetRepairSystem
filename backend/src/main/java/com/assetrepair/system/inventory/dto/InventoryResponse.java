package com.assetrepair.system.inventory.dto;

import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.InventorySource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryResponse {

    private Long id;
    private ComponentType componentType;
    private String brand;
    private String model;
    private String spec;
    private Integer quantity;
    private InventorySource source;
    private SourceAssetInfo sourceAsset;
    private RegisteredByInfo registeredBy;
    private String remark;
    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SourceAssetInfo {
        private Long id;
        private String assetCode;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RegisteredByInfo {
        private Long id;
        private String realName;
    }
}
