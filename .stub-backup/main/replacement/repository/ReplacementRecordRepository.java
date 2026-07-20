package com.assetrepair.system.replacement.repository;

import com.assetrepair.system.replacement.entity.ReplacementRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReplacementRecordRepository extends JpaRepository<ReplacementRecord, Long> {

    List<ReplacementRecord> findByAssetIdOrderByOperationTimeDesc(Long assetId);
}
