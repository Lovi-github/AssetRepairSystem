package com.assetrepair.system.allocation.repository;

import com.assetrepair.system.allocation.entity.AllocationRecord;
import com.assetrepair.system.common.enums.AllocationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AllocationRecordRepository extends JpaRepository<AllocationRecord, Long> {

    List<AllocationRecord> findByAssetIdOrderByOperationDateDesc(Long assetId);

    List<AllocationRecord> findByType(AllocationType type);
}
