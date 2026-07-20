package com.assetrepair.system.repair.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.repair.dto.RepairCreateRequest;
import com.assetrepair.system.repair.dto.RepairResponse;
import com.assetrepair.system.repair.entity.RepairRecord;
import com.assetrepair.system.repair.repository.RepairRecordRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RepairService {

    private final RepairRecordRepository repairRecordRepository;
    private final AssetRepository assetRepository;

    @Transactional
    public RepairResponse create(RepairCreateRequest request) {
        Asset asset = assetRepository.findById(request.getAssetId())
                .orElseThrow(() -> new BusinessException("资产不存在"));

        RepairRecord record = RepairRecord.builder()
                .asset(asset)
                .faultDescription(request.getFaultDescription())
                .repairContent(request.getRepairContent())
                .replacedParts(request.getReplacedParts())
                .repairPerson(request.getRepairPerson())
                .repairDate(request.getRepairDate())
                .repairResult(request.getRepairResult())
                .build();

        record = repairRecordRepository.save(record);
        return toResponse(record);
    }

    public Page<RepairResponse> list(String assetCode, String repairPerson,
                                     LocalDate repairDateStart, LocalDate repairDateEnd,
                                     Pageable pageable) {
        Specification<RepairRecord> spec = buildSpecification(assetCode, repairPerson,
                repairDateStart, repairDateEnd);
        Page<RepairRecord> page = repairRecordRepository.findAll(spec, pageable);
        return page.map(this::toResponse);
    }

    public List<RepairResponse> getByAssetId(Long assetId) {
        if (!assetRepository.existsById(assetId)) {
            throw new BusinessException("资产不存在");
        }
        List<RepairRecord> records = repairRecordRepository
                .findByAssetIdOrderByRepairDateDesc(assetId);
        return records.stream().map(this::toResponse).toList();
    }

    private Specification<RepairRecord> buildSpecification(String assetCode, String repairPerson,
                                                           LocalDate repairDateStart, LocalDate repairDateEnd) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(assetCode)) {
                Join<RepairRecord, Asset> assetJoin = root.join("asset");
                predicates.add(cb.like(assetJoin.get("assetCode"), "%" + assetCode + "%"));
            }

            if (StringUtils.hasText(repairPerson)) {
                predicates.add(cb.like(root.get("repairPerson"), "%" + repairPerson + "%"));
            }

            if (repairDateStart != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("repairDate"), repairDateStart));
            }

            if (repairDateEnd != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("repairDate"), repairDateEnd));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private RepairResponse toResponse(RepairRecord record) {
        return RepairResponse.builder()
                .id(record.getId())
                .asset(new RepairResponse.AssetInfo(
                        record.getAsset().getId(),
                        record.getAsset().getAssetCode()))
                .faultDescription(record.getFaultDescription())
                .repairContent(record.getRepairContent())
                .replacedParts(record.getReplacedParts())
                .repairPerson(record.getRepairPerson())
                .repairDate(record.getRepairDate())
                .repairResult(record.getRepairResult())
                .createdAt(record.getCreatedAt())
                .build();
    }
}
