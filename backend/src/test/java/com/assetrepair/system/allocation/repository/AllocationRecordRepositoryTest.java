package com.assetrepair.system.allocation.repository;

import com.assetrepair.system.allocation.entity.AllocationRecord;
import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.enums.AllocationType;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AllocationRecordRepositoryTest {

    @Autowired
    private AllocationRecordRepository allocationRecordRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private UserRepository userRepository;

    private User admin;
    private User employee;
    private Asset asset;

    @BeforeEach
    void setUp() {
        admin = userRepository.save(User.builder()
                .username("admin")
                .password("pass")
                .realName("管理员")
                .role(UserRole.IT_ADMIN)
                .department("IT部")
                .status(UserStatus.ACTIVE)
                .build());

        employee = userRepository.save(User.builder()
                .username("employee")
                .password("pass")
                .realName("员工A")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .build());

        asset = assetRepository.save(Asset.builder()
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build());
    }

    @Test
    void testFindByAssetIdOrderByOperationDateDesc() {
        AllocationRecord assignRecord = AllocationRecord.builder()
                .asset(asset)
                .user(employee)
                .type(AllocationType.ASSIGN)
                .operationDate(LocalDate.of(2026, 7, 10))
                .handler(admin)
                .build();

        AllocationRecord returnRecord = AllocationRecord.builder()
                .asset(asset)
                .user(employee)
                .type(AllocationType.RETURN)
                .operationDate(LocalDate.of(2026, 7, 20))
                .remark("归还")
                .handler(admin)
                .build();

        allocationRecordRepository.save(assignRecord);
        allocationRecordRepository.save(returnRecord);

        List<AllocationRecord> records =
                allocationRecordRepository.findByAssetIdOrderByOperationDateDesc(asset.getId());

        assertEquals(2, records.size());
        assertEquals(AllocationType.RETURN, records.get(0).getType());
        assertEquals(AllocationType.ASSIGN, records.get(1).getType());
        assertEquals(asset.getId(), records.get(0).getAsset().getId());
        assertEquals(asset.getId(), records.get(1).getAsset().getId());
    }

    @Test
    void testFindByType() {
        AllocationRecord assignRecord = AllocationRecord.builder()
                .asset(asset)
                .user(employee)
                .type(AllocationType.ASSIGN)
                .operationDate(LocalDate.of(2026, 7, 10))
                .handler(admin)
                .build();

        AllocationRecord returnRecord = AllocationRecord.builder()
                .asset(asset)
                .user(employee)
                .type(AllocationType.RETURN)
                .operationDate(LocalDate.of(2026, 7, 20))
                .handler(admin)
                .build();

        allocationRecordRepository.save(assignRecord);
        allocationRecordRepository.save(returnRecord);

        List<AllocationRecord> assignRecords =
                allocationRecordRepository.findByType(AllocationType.ASSIGN);
        List<AllocationRecord> returnRecords =
                allocationRecordRepository.findByType(AllocationType.RETURN);

        assertEquals(1, assignRecords.size());
        assertEquals(AllocationType.ASSIGN, assignRecords.get(0).getType());
        assertEquals(1, returnRecords.size());
        assertEquals(AllocationType.RETURN, returnRecords.get(0).getType());
    }

    @Test
    void testFindByType_NoRecords() {
        List<AllocationRecord> reclaimRecords =
                allocationRecordRepository.findByType(AllocationType.RECLAIM);

        assertTrue(reclaimRecords.isEmpty());
    }
}
