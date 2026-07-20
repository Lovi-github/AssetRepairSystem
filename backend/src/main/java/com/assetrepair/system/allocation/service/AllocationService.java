package com.assetrepair.system.allocation.service;

import com.assetrepair.system.allocation.dto.AllocationResponse;
import com.assetrepair.system.allocation.dto.AssignRequest;
import com.assetrepair.system.allocation.dto.ReturnRequest;
import com.assetrepair.system.allocation.entity.AllocationRecord;
import com.assetrepair.system.allocation.repository.AllocationRecordRepository;
import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AllocationType;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.SignStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AllocationService {

    private final AllocationRecordRepository allocationRecordRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;

    @Transactional
    public AllocationResponse assign(AssignRequest request, Long handlerId) {
        Asset asset = assetRepository.findById(request.getAssetId())
                .orElseThrow(() -> new BusinessException("资产不存在"));

        if (asset.getStatus() != AssetStatus.IN_STOCK) {
            throw new BusinessException("资产状态不正确，仅可在库资产可发放");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BusinessException("用户不存在"));

        User handler = userRepository.findById(handlerId)
                .orElseThrow(() -> new BusinessException("操作人不存在"));

        // Update asset
        asset.setStatus(AssetStatus.ASSIGNED);
        asset.setSignStatus(SignStatus.SIGNED);
        asset.setCurrentUser(user);
        asset.setAssignDate(request.getAssignDate());
        asset.setSignImage(request.getSignImage());
        assetRepository.save(asset);

        // Create allocation record
        AllocationRecord record = AllocationRecord.builder()
                .asset(asset)
                .user(user)
                .type(AllocationType.ASSIGN)
                .operationDate(request.getAssignDate())
                .signImage(request.getSignImage())
                .handler(handler)
                .build();
        record = allocationRecordRepository.save(record);

        return toResponse(record);
    }

    @Transactional
    public AllocationResponse returnAsset(ReturnRequest request, Long handlerId) {
        Asset asset = assetRepository.findById(request.getAssetId())
                .orElseThrow(() -> new BusinessException("资产不存在"));

        if (asset.getStatus() != AssetStatus.ASSIGNED) {
            throw new BusinessException("资产状态不正确，仅已领用资产可归还");
        }

        User handler = userRepository.findById(handlerId)
                .orElseThrow(() -> new BusinessException("操作人不存在"));

        User currentUser = asset.getCurrentUser();

        // Update asset back to stock
        asset.setStatus(AssetStatus.IN_STOCK);
        asset.setSignStatus(null);
        asset.setCurrentUser(null);
        asset.setAssignDate(null);
        asset.setSignImage(null);
        assetRepository.save(asset);

        // Create allocation record
        AllocationRecord record = AllocationRecord.builder()
                .asset(asset)
                .user(currentUser)
                .type(AllocationType.RETURN)
                .operationDate(request.getReturnDate())
                .remark(request.getRemark())
                .handler(handler)
                .build();
        record = allocationRecordRepository.save(record);

        return toResponse(record);
    }

    public List<AllocationResponse> getPendingReclaims() {
        List<Asset> pendingAssets = assetRepository.findByStatus(AssetStatus.PENDING_RECLAIM);
        return pendingAssets.stream()
                .map(asset -> AllocationResponse.builder()
                        .id(null)
                        .asset(new AllocationResponse.AssetInfo(
                                asset.getId(), asset.getAssetCode()))
                        .user(asset.getCurrentUser() != null
                                ? new AllocationResponse.UserInfo(
                                        asset.getCurrentUser().getId(),
                                        asset.getCurrentUser().getRealName())
                                : null)
                        .type(AllocationType.RECLAIM)
                        .build())
                .toList();
    }

    @Transactional
    public AllocationResponse confirmReclaim(Long assetId, Long handlerId) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new BusinessException("资产不存在"));

        if (asset.getStatus() != AssetStatus.PENDING_RECLAIM) {
            throw new BusinessException("资产状态不正确，仅待回收资产可确认回收");
        }

        User handler = userRepository.findById(handlerId)
                .orElseThrow(() -> new BusinessException("操作人不存在"));

        User currentUser = asset.getCurrentUser();

        // Update asset back to stock
        asset.setStatus(AssetStatus.IN_STOCK);
        asset.setSignStatus(null);
        asset.setCurrentUser(null);
        asset.setAssignDate(null);
        asset.setSignImage(null);
        assetRepository.save(asset);

        // Create allocation record
        AllocationRecord record = AllocationRecord.builder()
                .asset(asset)
                .user(currentUser)
                .type(AllocationType.RECLAIM)
                .operationDate(LocalDate.now())
                .handler(handler)
                .build();
        record = allocationRecordRepository.save(record);

        return toResponse(record);
    }

    public List<AllocationResponse> getHistory(Long assetId) {
        List<AllocationRecord> records =
                allocationRecordRepository.findByAssetIdOrderByOperationDateDesc(assetId);
        return records.stream()
                .map(this::toResponse)
                .toList();
    }

    private AllocationResponse toResponse(AllocationRecord record) {
        AllocationResponse.AssetInfo assetInfo = new AllocationResponse.AssetInfo(
                record.getAsset().getId(), record.getAsset().getAssetCode());
        AllocationResponse.UserInfo userInfo = new AllocationResponse.UserInfo(
                record.getUser().getId(), record.getUser().getRealName());
        AllocationResponse.UserInfo handlerInfo = new AllocationResponse.UserInfo(
                record.getHandler().getId(), record.getHandler().getRealName());

        return AllocationResponse.builder()
                .id(record.getId())
                .asset(assetInfo)
                .user(userInfo)
                .type(record.getType())
                .operationDate(record.getOperationDate())
                .signImage(record.getSignImage())
                .handler(handlerInfo)
                .remark(record.getRemark())
                .createdAt(record.getCreatedAt())
                .build();
    }
}
