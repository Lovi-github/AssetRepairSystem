package com.assetrepair.system.asset.repository;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AssetRepositoryTest {

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private UserRepository userRepository;

    private User admin;
    private User employee;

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
    }

    @Test
    void testFindByAssetCode() {
        // Arrange
        Asset asset = Asset.builder()
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();
        assetRepository.save(asset);

        // Act
        Optional<Asset> found = assetRepository.findByAssetCode("PC-202607-001");

        // Assert
        assertTrue(found.isPresent());
        assertEquals("PC-202607-001", found.get().getAssetCode());
        assertEquals("Dell", found.get().getBrand());
    }

    @Test
    void testFindByCurrentUser_Id() {
        // Arrange
        Asset asset1 = Asset.builder()
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.ASSIGNED)
                .currentUser(employee)
                .assignDate(LocalDate.now())
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();

        Asset asset2 = Asset.builder()
                .assetCode("NB-202607-001")
                .assetType(AssetType.LAPTOP)
                .brand("Lenovo")
                .model("ThinkPad X1")
                .status(AssetStatus.ASSIGNED)
                .currentUser(employee)
                .assignDate(LocalDate.now())
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();

        assetRepository.save(asset1);
        assetRepository.save(asset2);

        // Act
        List<Asset> found = assetRepository.findByCurrentUser_Id(employee.getId());

        // Assert
        assertEquals(2, found.size());
        assertTrue(found.stream().allMatch(a -> a.getCurrentUser().getId().equals(employee.getId())));
    }

    @Test
    void testCountByAssetCodeStartingWith() {
        // Arrange
        Asset asset1 = Asset.builder()
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();

        Asset asset2 = Asset.builder()
                .assetCode("PC-202607-002")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7090")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();

        Asset asset3 = Asset.builder()
                .assetCode("NB-202607-001")
                .assetType(AssetType.LAPTOP)
                .brand("Lenovo")
                .model("ThinkPad X1")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();

        assetRepository.save(asset1);
        assetRepository.save(asset2);
        assetRepository.save(asset3);

        // Act
        long pcCount = assetRepository.countByAssetCodeStartingWith("PC-");
        long nbCount = assetRepository.countByAssetCodeStartingWith("NB-");

        // Assert
        assertEquals(2, pcCount);
        assertEquals(1, nbCount);
    }

    @Test
    void testFindByStatus() {
        // Arrange
        Asset inStock = Asset.builder()
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();

        Asset assigned = Asset.builder()
                .assetCode("PC-202607-002")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7090")
                .status(AssetStatus.ASSIGNED)
                .currentUser(employee)
                .assignDate(LocalDate.now())
                .registeredBy(admin)
                .registeredDate(LocalDate.now())
                .build();

        assetRepository.save(inStock);
        assetRepository.save(assigned);

        // Act
        List<Asset> inStockList = assetRepository.findByStatus(AssetStatus.IN_STOCK);
        List<Asset> assignedList = assetRepository.findByStatus(AssetStatus.ASSIGNED);

        // Assert
        assertEquals(1, inStockList.size());
        assertEquals(1, assignedList.size());
    }
}
