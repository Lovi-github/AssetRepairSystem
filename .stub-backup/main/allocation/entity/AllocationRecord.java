package com.assetrepair.system.allocation.entity;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.AllocationType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "allocation_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllocationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AllocationType type;

    @Column(name = "operation_date", nullable = false)
    private LocalDate operationDate;

    @Column(name = "sign_image", length = 500)
    private String signImage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handler_id", nullable = false)
    private User handler;

    @Column(length = 500)
    private String remark;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
