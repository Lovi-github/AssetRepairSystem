package com.assetrepair.system.repair.entity;

import com.assetrepair.system.asset.entity.Asset;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "repair_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepairRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "fault_description", nullable = false, length = 1000)
    private String faultDescription;

    @Column(name = "repair_content", nullable = false, length = 1000)
    private String repairContent;

    @Column(name = "replaced_parts", length = 500)
    private String replacedParts;

    @Column(name = "repair_person", nullable = false, length = 50)
    private String repairPerson;

    @Column(name = "repair_date", nullable = false)
    private LocalDate repairDate;

    @Column(name = "repair_result", nullable = false, length = 200)
    private String repairResult;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
