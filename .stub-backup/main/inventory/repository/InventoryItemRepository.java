package com.assetrepair.system.inventory.repository;

import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.InventorySource;
import com.assetrepair.system.inventory.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long>,
        JpaSpecificationExecutor<InventoryItem> {

    List<InventoryItem> findByComponentType(ComponentType type);

    List<InventoryItem> findBySource(InventorySource source);
}
