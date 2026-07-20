package com.assetrepair.system.inventory.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.InventorySource;
import com.assetrepair.system.inventory.dto.InventoryCreateRequest;
import com.assetrepair.system.inventory.dto.InventoryResponse;
import com.assetrepair.system.inventory.dto.InventoryUpdateRequest;
import com.assetrepair.system.inventory.entity.InventoryItem;
import com.assetrepair.system.inventory.repository.InventoryItemRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;
    private final UserRepository userRepository;
    private final AssetRepository assetRepository;

    public Page<InventoryResponse> list(ComponentType componentType, String keyword,
                                         InventorySource source, Pageable pageable) {
        Specification<InventoryItem> spec = buildSpecification(componentType, keyword, source);
        Page<InventoryItem> itemPage = inventoryItemRepository.findAll(spec, pageable);
        return itemPage.map(this::toResponse);
    }

    @Transactional
    public InventoryResponse create(InventoryCreateRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        InventoryItem item = InventoryItem.builder()
                .componentType(request.getComponentType())
                .brand(request.getBrand())
                .model(request.getModel())
                .spec(request.getSpec())
                .quantity(request.getQuantity())
                .source(request.getSource())
                .registeredBy(user)
                .remark(request.getRemark())
                .build();

        item = inventoryItemRepository.save(item);
        return toResponse(item);
    }

    @Transactional
    public InventoryResponse update(Long id, InventoryUpdateRequest request) {
        InventoryItem item = inventoryItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException("库存项不存在"));

        if (request.getBrand() != null) {
            item.setBrand(request.getBrand());
        }
        if (request.getModel() != null) {
            item.setModel(request.getModel());
        }
        if (request.getSpec() != null) {
            item.setSpec(request.getSpec());
        }
        if (request.getQuantity() != null) {
            item.setQuantity(request.getQuantity());
        }
        if (request.getRemark() != null) {
            item.setRemark(request.getRemark());
        }

        item = inventoryItemRepository.save(item);
        return toResponse(item);
    }

    public InventoryResponse getTransactions(Long id) {
        InventoryItem item = inventoryItemRepository.findById(id)
                .orElseThrow(() -> new BusinessException("库存项不存在"));
        return toResponse(item);
    }

    @Transactional
    public void deductInventory(ComponentType componentType, String spec) {
        Specification<InventoryItem> specQuery = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("componentType"), componentType));
            predicates.add(cb.equal(root.get("spec"), spec));
            predicates.add(cb.greaterThan(root.get("quantity"), 0));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        List<InventoryItem> items = inventoryItemRepository.findAll(specQuery);
        for (InventoryItem item : items) {
            if (item.getQuantity() > 0) {
                item.setQuantity(item.getQuantity() - 1);
                inventoryItemRepository.save(item);
                break;
            }
        }
    }

    @Transactional
    public InventoryResponse addRecycledItem(ComponentType componentType, String brand,
                                               String model, String spec,
                                               Long sourceAssetId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Asset sourceAsset = assetRepository.findById(sourceAssetId)
                .orElseThrow(() -> new BusinessException("源资产不存在"));

        InventoryItem item = InventoryItem.builder()
                .componentType(componentType)
                .brand(brand)
                .model(model)
                .spec(spec)
                .quantity(1)
                .source(InventorySource.RECYCLED)
                .sourceAsset(sourceAsset)
                .registeredBy(user)
                .build();

        item = inventoryItemRepository.save(item);
        return toResponse(item);
    }

    private Specification<InventoryItem> buildSpecification(ComponentType componentType,
                                                             String keyword,
                                                             InventorySource source) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (componentType != null) {
                predicates.add(cb.equal(root.get("componentType"), componentType));
            }

            if (source != null) {
                predicates.add(cb.equal(root.get("source"), source));
            }

            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("model")), pattern),
                        cb.like(cb.lower(root.get("spec")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private InventoryResponse toResponse(InventoryItem item) {
        InventoryResponse.SourceAssetInfo sourceAssetInfo = null;
        if (item.getSourceAsset() != null) {
            sourceAssetInfo = InventoryResponse.SourceAssetInfo.builder()
                    .id(item.getSourceAsset().getId())
                    .assetCode(item.getSourceAsset().getAssetCode())
                    .build();
        }

        InventoryResponse.RegisteredByInfo registeredByInfo = InventoryResponse.RegisteredByInfo.builder()
                .id(item.getRegisteredBy().getId())
                .realName(item.getRegisteredBy().getRealName())
                .build();

        return InventoryResponse.builder()
                .id(item.getId())
                .componentType(item.getComponentType())
                .brand(item.getBrand())
                .model(item.getModel())
                .spec(item.getSpec())
                .quantity(item.getQuantity())
                .source(item.getSource())
                .sourceAsset(sourceAssetInfo)
                .registeredBy(registeredByInfo)
                .remark(item.getRemark())
                .createdAt(item.getCreatedAt())
                .build();
    }
}
