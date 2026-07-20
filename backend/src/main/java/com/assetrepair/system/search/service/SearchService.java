package com.assetrepair.system.search.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.search.dto.SearchResultDTO;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final AssetRepository assetRepository;

    public Page<SearchResultDTO> searchAssets(String keyword, LocalDate minWarranty,
                                              LocalDate registeredStart, LocalDate registeredEnd,
                                              Pageable pageable, Long currentUserId, String currentUserRole) {
        Specification<Asset> spec = buildSearchSpecification(keyword, minWarranty,
                registeredStart, registeredEnd, currentUserId, currentUserRole);
        Page<Asset> assetPage = assetRepository.findAll(spec, pageable);
        return assetPage.map(this::toSearchResult);
    }

    private Specification<Asset> buildSearchSpecification(String keyword, LocalDate minWarranty,
                                                          LocalDate registeredStart, LocalDate registeredEnd,
                                                          Long currentUserId, String currentUserRole) {
        return (Root<Asset> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            Join<Asset, User> currentUserJoin = root.join("currentUser", JoinType.LEFT);

            // Keyword fuzzy search: matches across multiple fields with OR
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

            // Warranty coverage filter: warrantyEndDate >= minWarranty
            if (minWarranty != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("warrantyEndDate"), minWarranty));
            }

            // Registered date range filter
            if (registeredStart != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("registeredDate"), registeredStart));
            }
            if (registeredEnd != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("registeredDate"), registeredEnd));
            }

            // Permission filtering: IT_ADMIN sees all; others see only their own assets
            if (currentUserRole != null) {
                UserRole role = UserRole.valueOf(currentUserRole);
                if (role != UserRole.IT_ADMIN) {
                    predicates.add(cb.equal(currentUserJoin.get("id"), currentUserId));
                }
            }

            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private SearchResultDTO toSearchResult(Asset asset) {
        return SearchResultDTO.builder()
                .id(asset.getId())
                .assetCode(asset.getAssetCode())
                .assetType(asset.getAssetType())
                .brand(asset.getBrand())
                .model(asset.getModel())
                .specCpu(asset.getSpecCpu())
                .specMemory(asset.getSpecMemory())
                .specDisk(asset.getSpecDisk())
                .department(asset.getDepartment())
                .currentUserName(asset.getCurrentUser() != null
                        ? asset.getCurrentUser().getRealName() : null)
                .status(asset.getStatus())
                .registeredDate(asset.getRegisteredDate())
                .warrantyEndDate(asset.getWarrantyEndDate())
                .build();
    }
}
