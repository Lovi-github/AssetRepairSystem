package com.assetrepair.system.asset.repository;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.common.enums.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long>, JpaSpecificationExecutor<Asset> {

    Optional<Asset> findByAssetCode(String assetCode);

    List<Asset> findByCurrentUser_Id(Long userId);

    List<Asset> findByStatus(AssetStatus status);

    long countByAssetCodeStartingWith(String prefix);
}
