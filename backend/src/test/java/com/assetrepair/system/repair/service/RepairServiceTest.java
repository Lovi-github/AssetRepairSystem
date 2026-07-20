package com.assetrepair.system.repair.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.repair.dto.RepairCreateRequest;
import com.assetrepair.system.repair.dto.RepairResponse;
import com.assetrepair.system.repair.entity.RepairRecord;
import com.assetrepair.system.repair.repository.RepairRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepairServiceTest {

    @Mock
    private RepairRecordRepository repairRecordRepository;
    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private RepairService repairService;

    private Asset asset;
    private RepairCreateRequest request;

    @BeforeEach
    void setUp() {
        asset = Asset.builder()
                .id(1L).assetCode("PC-202607-001").assetType(AssetType.DESKTOP)
                .brand("Dell").model("OptiPlex").status(AssetStatus.ASSIGNED).build();

        request = new RepairCreateRequest();
        request.setAssetId(1L);
        request.setFaultDescription("蓝屏故障");
        request.setRepairContent("更换内存");
        request.setReplacedParts("Kingston 8GB → Samsung 16GB");
        request.setRepairPerson("王五");
        request.setRepairDate(LocalDate.of(2026, 7, 15));
        request.setRepairResult("已修复");
    }

    @Test
    void shouldCreateRepairRecord() {
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(repairRecordRepository.save(any(RepairRecord.class)))
                .thenAnswer(inv -> {
                    RepairRecord r = inv.getArgument(0);
                    r.setId(1L);
                    return r;
                });

        RepairResponse result = repairService.create(request);

        assertThat(result).isNotNull();
        assertThat(result.getFaultDescription()).isEqualTo("蓝屏故障");
        assertThat(result.getAsset().getId()).isEqualTo(1L);
        verify(repairRecordRepository).save(any(RepairRecord.class));
    }

    @Test
    void shouldThrowWhenAssetNotFound() {
        when(assetRepository.findById(99L)).thenReturn(Optional.empty());
        request.setAssetId(99L);

        assertThatThrownBy(() -> repairService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");
    }

    @Test
    void shouldListRepairsByAssetCode() {
        RepairRecord record = buildRepairRecord();
        Page<RepairRecord> page = new PageImpl<>(List.of(record));
        when(repairRecordRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        Page<RepairResponse> result = repairService.list(
                "PC-202607", null, null, null, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getFaultDescription()).isEqualTo("蓝屏故障");
    }

    @Test
    void shouldListByRepairPerson() {
        RepairRecord record = buildRepairRecord();
        Page<RepairRecord> page = new PageImpl<>(List.of(record));
        when(repairRecordRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        Page<RepairResponse> result = repairService.list(
                null, "王五", null, null, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void shouldGetByAssetId() {
        RepairRecord record = buildRepairRecord();
        when(assetRepository.existsById(1L)).thenReturn(true);
        when(repairRecordRepository.findByAssetIdOrderByRepairDateDesc(1L))
                .thenReturn(List.of(record));

        List<RepairResponse> result = repairService.getByAssetId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRepairPerson()).isEqualTo("王五");
    }

    @Test
    void shouldThrowWhenGetByAssetIdNotFound() {
        when(assetRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> repairService.getByAssetId(99L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");
    }

    private RepairRecord buildRepairRecord() {
        return RepairRecord.builder()
                .id(1L).asset(asset)
                .faultDescription("蓝屏故障").repairContent("更换内存")
                .replacedParts("Kingston 8GB → Samsung 16GB")
                .repairPerson("王五").repairDate(LocalDate.of(2026, 7, 15))
                .repairResult("已修复").build();
    }
}
