package com.assetrepair.system.application.entity;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "application")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;

    @Column(name = "brand_requested", nullable = false, length = 100)
    private String brandRequested;

    @Column(name = "spec_requested", nullable = false, length = 500)
    private String specRequested;

    @Column(length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private User approver;

    @Column(name = "approve_comment", length = 500)
    private String approveComment;

    @Column(name = "approve_date")
    private LocalDateTime approveDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "it_handler_id")
    private User itHandler;

    @Column(name = "execute_date")
    private LocalDateTime executeDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resulted_asset_id")
    private Asset resultedAsset;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
