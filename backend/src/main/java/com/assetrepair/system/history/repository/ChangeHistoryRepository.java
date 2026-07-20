package com.assetrepair.system.history.repository;

import com.assetrepair.system.history.entity.ChangeHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChangeHistoryRepository extends JpaRepository<ChangeHistory, Long> {

    List<ChangeHistory> findByAssetIdOrderByOperationTimeDesc(Long assetId);
}
