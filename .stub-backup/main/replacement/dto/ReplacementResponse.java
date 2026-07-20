package com.assetrepair.system.replacement.dto;

import com.assetrepair.system.common.enums.DisposalType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplacementResponse {

    private Long id;
    private AssetInfo asset;
    private String oldComponent;
    private String newComponent;
    private DisposalType disposal;
    private Long inventoryItemId;
    private OperatorInfo operator;
    private LocalDateTime operationTime;
    private String remark;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AssetInfo {
        private Long id;
        private String assetCode;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OperatorInfo {
        private Long id;
        private String realName;
    }
}
