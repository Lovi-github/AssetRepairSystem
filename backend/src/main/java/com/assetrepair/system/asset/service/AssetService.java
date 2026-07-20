package com.assetrepair.system.asset.service;

import com.assetrepair.system.asset.dto.*;
import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.util.AssetCodeGenerator;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final AssetCodeGenerator assetCodeGenerator;

    public Page<AssetListResponse> list(String keyword, AssetType assetType, AssetStatus status,
                                        String department, Boolean warrantyExpiring,
                                        Pageable pageable, Long currentUserId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        Specification<Asset> spec = buildSpecification(keyword, assetType, status,
                department, warrantyExpiring, currentUserId, currentUser.getRole());

        Page<Asset> assetPage = assetRepository.findAll(spec, pageable);
        return assetPage.map(this::toListResponse);
    }

    public AssetDetailResponse getById(Long id, Long currentUserId) {
        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new BusinessException("资产不存在"));

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        // Permission check: non-admin users can only view assets assigned to them
        if (currentUser.getRole() != UserRole.IT_ADMIN) {
            if (asset.getCurrentUser() == null
                    || !asset.getCurrentUser().getId().equals(currentUserId)) {
                throw new BusinessException(403, "无权查看该资产");
            }
        }

        return toDetailResponse(asset);
    }

    @Transactional
    public AssetListResponse create(AssetCreateRequest request, Long currentUserId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (currentUser.getRole() != UserRole.IT_ADMIN) {
            throw new BusinessException(403, "无权限执行此操作");
        }

        // Generate asset code
        long count = assetRepository.countByAssetCodeStartingWith(
                request.getAssetType().getCode() + "-");
        String assetCode = assetCodeGenerator.generateNext(request.getAssetType(), count);

        Asset asset = Asset.builder()
                .assetCode(assetCode)
                .assetType(request.getAssetType())
                .brand(request.getBrand())
                .model(request.getModel())
                .productionDate(request.getProductionDate())
                .warrantyEndDate(request.getWarrantyEndDate())
                .specCpu(request.getSpecCpu())
                .specMemory(request.getSpecMemory())
                .specDisk(request.getSpecDisk())
                .specMotherboard(request.getSpecMotherboard())
                .specGpu(request.getSpecGpu())
                .department(request.getDepartment())
                .status(AssetStatus.IN_STOCK)
                .registeredBy(currentUser)
                .registeredDate(LocalDate.now())
                .remark(request.getRemark())
                .build();

        asset = assetRepository.save(asset);

        // TODO: P9 - 生成 STOCK_IN 变更记录，待 ChangeHistory 模块完成后启用
        // ChangeHistory history = ChangeHistory.builder()
        //     .asset(asset)
        //     .changeType(ChangeType.STOCK_IN)
        //     .changeContent("资产入库：" + assetCode + " (" + request.getBrand() + " " + request.getModel() + ")")
        //     .operator(currentUser)
        //     .operationTime(LocalDateTime.now())
        //     .build();
        // changeHistoryRepository.save(history);

        return toListResponse(asset);
    }

    @Transactional
    public AssetDetailResponse update(Long id, AssetUpdateRequest request, Long currentUserId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (currentUser.getRole() != UserRole.IT_ADMIN) {
            throw new BusinessException(403, "无权限执行此操作");
        }

        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new BusinessException("资产不存在"));

        StringBuilder changeLog = new StringBuilder();

        if (request.getBrand() != null && !request.getBrand().equals(asset.getBrand())) {
            changeLog.append("品牌:").append(asset.getBrand()).append("→").append(request.getBrand()).append("; ");
            asset.setBrand(request.getBrand());
        }
        if (request.getModel() != null && !request.getModel().equals(asset.getModel())) {
            changeLog.append("型号:").append(asset.getModel()).append("→").append(request.getModel()).append("; ");
            asset.setModel(request.getModel());
        }
        if (request.getAssetType() != null && !request.getAssetType().equals(asset.getAssetType())) {
            changeLog.append("资产类型:").append(asset.getAssetType()).append("→").append(request.getAssetType()).append("; ");
            asset.setAssetType(request.getAssetType());
        }
        if (request.getProductionDate() != null && !request.getProductionDate().equals(asset.getProductionDate())) {
            changeLog.append("生产日期:").append(asset.getProductionDate()).append("→").append(request.getProductionDate()).append("; ");
            asset.setProductionDate(request.getProductionDate());
        }
        if (request.getWarrantyEndDate() != null && !request.getWarrantyEndDate().equals(asset.getWarrantyEndDate())) {
            changeLog.append("保修截止:").append(asset.getWarrantyEndDate()).append("→").append(request.getWarrantyEndDate()).append("; ");
            asset.setWarrantyEndDate(request.getWarrantyEndDate());
        }
        if (request.getSpecCpu() != null && !request.getSpecCpu().equals(asset.getSpecCpu())) {
            changeLog.append("CPU:").append(asset.getSpecCpu()).append("→").append(request.getSpecCpu()).append("; ");
            asset.setSpecCpu(request.getSpecCpu());
        }
        if (request.getSpecMemory() != null && !request.getSpecMemory().equals(asset.getSpecMemory())) {
            changeLog.append("内存:").append(asset.getSpecMemory()).append("→").append(request.getSpecMemory()).append("; ");
            asset.setSpecMemory(request.getSpecMemory());
        }
        if (request.getSpecDisk() != null && !request.getSpecDisk().equals(asset.getSpecDisk())) {
            changeLog.append("硬盘:").append(asset.getSpecDisk()).append("→").append(request.getSpecDisk()).append("; ");
            asset.setSpecDisk(request.getSpecDisk());
        }
        if (request.getSpecMotherboard() != null && !request.getSpecMotherboard().equals(asset.getSpecMotherboard())) {
            changeLog.append("主板:").append(asset.getSpecMotherboard()).append("→").append(request.getSpecMotherboard()).append("; ");
            asset.setSpecMotherboard(request.getSpecMotherboard());
        }
        if (request.getSpecGpu() != null && !request.getSpecGpu().equals(asset.getSpecGpu())) {
            changeLog.append("显卡:").append(asset.getSpecGpu()).append("→").append(request.getSpecGpu()).append("; ");
            asset.setSpecGpu(request.getSpecGpu());
        }
        if (request.getDepartment() != null && !request.getDepartment().equals(asset.getDepartment())) {
            changeLog.append("部门:").append(asset.getDepartment()).append("→").append(request.getDepartment()).append("; ");
            asset.setDepartment(request.getDepartment());
        }
        if (request.getRemark() != null && !request.getRemark().equals(asset.getRemark())) {
            changeLog.append("备注:").append(asset.getRemark()).append("→").append(request.getRemark()).append("; ");
            asset.setRemark(request.getRemark());
        }

        asset = assetRepository.save(asset);

        if (!changeLog.isEmpty()) {
            // TODO: P9 - 生成 INFO_UPDATE 变更记录，待 ChangeHistory 模块完成后启用
            // ChangeHistory history = ChangeHistory.builder()
            //     .asset(asset)
            //     .changeType(ChangeType.INFO_UPDATE)
            //     .changeContent("资产信息更新：" + changeLog.toString())
            //     .operator(currentUser)
            //     .operationTime(LocalDateTime.now())
            //     .build();
            // changeHistoryRepository.save(history);
        }

        return toDetailResponse(asset);
    }

    @Transactional
    public void delete(Long id, Long currentUserId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (currentUser.getRole() != UserRole.IT_ADMIN) {
            throw new BusinessException(403, "无权限执行此操作");
        }

        Asset asset = assetRepository.findById(id)
                .orElseThrow(() -> new BusinessException("资产不存在"));

        if (asset.getStatus() != AssetStatus.IN_STOCK) {
            throw new BusinessException("资产已领用，无法删除");
        }

        assetRepository.delete(asset);
    }

    private Specification<Asset> buildSpecification(String keyword, AssetType assetType,
                                                    AssetStatus status, String department,
                                                    Boolean warrantyExpiring,
                                                    Long currentUserId, UserRole currentUserRole) {
        return (Root<Asset> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            Join<Asset, User> currentUserJoin = root.join("currentUser", JoinType.LEFT);

            // Keyword search: match against multiple fields
            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("assetCode")), pattern),
                        cb.like(cb.lower(root.get("brand")), pattern),
                        cb.like(cb.lower(root.get("model")), pattern),
                        cb.like(cb.lower(root.get("specCpu")), pattern),
                        cb.like(cb.lower(root.get("specMemory")), pattern),
                        cb.like(cb.lower(root.get("specDisk")), pattern),
                        cb.like(cb.lower(currentUserJoin.get("realName")), pattern),
                        cb.like(cb.lower(root.get("department")), pattern)
                ));
            }

            // Exact match filters
            if (assetType != null) {
                predicates.add(cb.equal(root.get("assetType"), assetType));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (StringUtils.hasText(department)) {
                predicates.add(cb.equal(root.get("department"), department));
            }

            // Warranty expiring: warrantyEndDate between today and today+30
            if (Boolean.TRUE.equals(warrantyExpiring)) {
                LocalDate today = LocalDate.now();
                LocalDate thirtyDaysLater = today.plusDays(30);
                predicates.add(cb.greaterThanOrEqualTo(root.get("warrantyEndDate"), today));
                predicates.add(cb.lessThanOrEqualTo(root.get("warrantyEndDate"), thirtyDaysLater));
            }

            // Permission filtering: non-admin users can only see assets assigned to them
            if (currentUserRole != UserRole.IT_ADMIN) {
                predicates.add(cb.equal(currentUserJoin.get("id"), currentUserId));
            }

            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private AssetListResponse toListResponse(Asset asset) {
        return AssetListResponse.builder()
                .id(asset.getId())
                .assetCode(asset.getAssetCode())
                .assetType(asset.getAssetType())
                .brand(asset.getBrand())
                .model(asset.getModel())
                .specCpu(asset.getSpecCpu())
                .specMemory(asset.getSpecMemory())
                .specDisk(asset.getSpecDisk())
                .currentUserName(asset.getCurrentUser() != null
                        ? asset.getCurrentUser().getRealName() : null)
                .department(asset.getDepartment())
                .assignDate(asset.getAssignDate())
                .status(asset.getStatus())
                .registeredByName(asset.getRegisteredBy().getRealName())
                .registeredDate(asset.getRegisteredDate())
                .warrantyEndDate(asset.getWarrantyEndDate())
                .build();
    }

    private AssetDetailResponse toDetailResponse(Asset asset) {
        AssetDetailResponse.CurrentUserInfo currentUserInfo = null;
        if (asset.getCurrentUser() != null) {
            currentUserInfo = AssetDetailResponse.CurrentUserInfo.builder()
                    .id(asset.getCurrentUser().getId())
                    .realName(asset.getCurrentUser().getRealName())
                    .department(asset.getCurrentUser().getDepartment())
                    .build();
        }

        AssetDetailResponse.RegisteredByInfo registeredByInfo = AssetDetailResponse.RegisteredByInfo.builder()
                .id(asset.getRegisteredBy().getId())
                .realName(asset.getRegisteredBy().getRealName())
                .build();

        return AssetDetailResponse.builder()
                .id(asset.getId())
                .assetCode(asset.getAssetCode())
                .assetType(asset.getAssetType())
                .brand(asset.getBrand())
                .model(asset.getModel())
                .productionDate(asset.getProductionDate())
                .warrantyEndDate(asset.getWarrantyEndDate())
                .specCpu(asset.getSpecCpu())
                .specMemory(asset.getSpecMemory())
                .specDisk(asset.getSpecDisk())
                .specMotherboard(asset.getSpecMotherboard())
                .specGpu(asset.getSpecGpu())
                .department(asset.getDepartment())
                .currentUser(currentUserInfo)
                .assignDate(asset.getAssignDate())
                .status(asset.getStatus())
                .signStatus(asset.getSignStatus())
                .signImage(asset.getSignImage())
                .registeredBy(registeredByInfo)
                .registeredDate(asset.getRegisteredDate())
                .remark(asset.getRemark())
                .createdAt(asset.getCreatedAt())
                .updatedAt(asset.getUpdatedAt())
                .repairRecords(new ArrayList<>())
                .changeHistories(new ArrayList<>())
                .build();
    }
}
