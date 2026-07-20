package com.assetrepair.system.repair.repository;

import com.assetrepair.system.repair.entity.RepairRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface RepairRecordRepository extends JpaRepository<RepairRecord, Long>,
        JpaSpecificationExecutor<RepairRecord> {

    List<RepairRecord> findByAssetIdOrderByRepairDateDesc(Long assetId);
}
