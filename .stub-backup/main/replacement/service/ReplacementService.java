package com.assetrepair.system.replacement.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.DisposalType;
import com.assetrepair.system.common.enums.InventorySource;
import com.assetrepair.system.inventory.entity.InventoryItem;
import com.assetrepair.system.inventory.repository.InventoryItemRepository;
import com.assetrepair.system.replacement.dto.ReplacementCreateRequest;
import com.assetrepair.system.replacement.dto.ReplacementResponse;
import com.assetrepair.system.replacement.entity.ReplacementRecord;
import com.assetrepair.system.replacement.repository.ReplacementRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReplacementService {

    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final ReplacementRecordRepository replacementRecordRepository;
    private final InventoryItemRepository inventoryItemRepository;

    @Transactional
    public ReplacementResponse create(ReplacementCreateRequest request, Long operatorId) {
        Asset asset = assetRepository.findById(request.getAssetId())
                .orElseThrow(() -> new BusinessException("资产不存在"));

        User operator = userRepository.findById(operatorId)
                .orElseThrow(() -> new BusinessException("操作员不存在"));

        // Detect component type from the new component name
        ComponentType componentType = detectComponentType(request.getNewComponent());

        // Update the asset's spec field for the detected component type
        updateAssetSpec(asset, componentType, request.getNewComponent());
        assetRepository.save(asset);

        // If RECYCLED, create an inventory item for the old component
        InventoryItem inventoryItem = null;
        if (request.getDisposal() == DisposalType.RECYCLED) {
            inventoryItem = InventoryItem.builder()
                    .componentType(componentType)
                    .source(InventorySource.RECYCLED)
                    .sourceAsset(asset)
                    .quantity(1)
                    .registeredBy(operator)
                    .remark("替换旧件: " + request.getOldComponent())
                    .build();
            inventoryItem = inventoryItemRepository.save(inventoryItem);
        }

        // Create replacement record
        ReplacementRecord record = ReplacementRecord.builder()
                .asset(asset)
                .oldComponent(request.getOldComponent())
                .newComponent(request.getNewComponent())
                .disposal(request.getDisposal())
                .inventoryItem(inventoryItem)
                .operator(operator)
                .operationTime(LocalDateTime.now())
                .remark(request.getRemark())
                .build();

        record = replacementRecordRepository.save(record);

        return toResponse(record);
    }

    public List<ReplacementResponse> getByAssetId(Long assetId) {
        List<ReplacementRecord> records = replacementRecordRepository
                .findByAssetIdOrderByOperationTimeDesc(assetId);
        return records.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private void updateAssetSpec(Asset asset, ComponentType type, String newComponent) {
        switch (type) {
            case CPU -> asset.setSpecCpu(newComponent);
            case MEMORY -> asset.setSpecMemory(newComponent);
            case DISK -> asset.setSpecDisk(newComponent);
            case MOTHERBOARD -> asset.setSpecMotherboard(newComponent);
            case GPU -> asset.setSpecGpu(newComponent);
            // KEYBOARD, MOUSE, OTHER: no spec field to update
            default -> {}
        }
    }

    private ComponentType detectComponentType(String componentName) {
        if (componentName == null) {
            return ComponentType.OTHER;
        }
        String lower = componentName.toLowerCase();
        if (lower.contains("内存") || lower.contains("memory") || lower.contains("mem") || lower.contains("ram")) {
            return ComponentType.MEMORY;
        }
        if (lower.contains("磁盘") || lower.contains("硬盘") || lower.contains("disk") || lower.contains("ssd") || lower.contains("hdd")) {
            return ComponentType.DISK;
        }
        if (lower.contains("cpu") || lower.contains("处理器")) {
            return ComponentType.CPU;
        }
        if (lower.contains("主板") || lower.contains("motherboard")) {
            return ComponentType.MOTHERBOARD;
        }
        if (lower.contains("显卡") || lower.contains("gpu")) {
            return ComponentType.GPU;
        }
        if (lower.contains("键盘") || lower.contains("keyboard")) {
            return ComponentType.KEYBOARD;
        }
        if (lower.contains("鼠标") || lower.contains("mouse")) {
            return ComponentType.MOUSE;
        }
        return ComponentType.OTHER;
    }

    private ReplacementResponse toResponse(ReplacementRecord record) {
        ReplacementResponse.AssetInfo assetInfo = ReplacementResponse.AssetInfo.builder()
                .id(record.getAsset().getId())
                .assetCode(record.getAsset().getAssetCode())
                .build();

        ReplacementResponse.OperatorInfo operatorInfo = ReplacementResponse.OperatorInfo.builder()
                .id(record.getOperator().getId())
                .realName(record.getOperator().getRealName())
                .build();

        return ReplacementResponse.builder()
                .id(record.getId())
                .asset(assetInfo)
                .oldComponent(record.getOldComponent())
                .newComponent(record.getNewComponent())
                .disposal(record.getDisposal())
                .inventoryItemId(record.getInventoryItem() != null
                        ? record.getInventoryItem().getId() : null)
                .operator(operatorInfo)
                .operationTime(record.getOperationTime())
                .remark(record.getRemark())
                .build();
    }
}
