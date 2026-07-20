package com.assetrepair.system.replacement.entity;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.DisposalType;
import com.assetrepair.system.inventory.entity.InventoryItem;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "replacement_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReplacementRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "old_component", nullable = false, length = 300)
    private String oldComponent;

    @Column(name = "new_component", nullable = false, length = 300)
    private String newComponent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DisposalType disposal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id")
    private InventoryItem inventoryItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operator", nullable = false)
    private User operator;

    @Column(name = "operation_time", nullable = false)
    private LocalDateTime operationTime;

    @Column(length = 500)
    private String remark;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
