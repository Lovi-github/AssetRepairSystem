package com.assetrepair.system.search.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.search.dto.SearchResultDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private SearchService searchService;

    private User createITAdmin() {
        return User.builder()
                .id(1L)
                .username("admin")
                .realName("adminName")
                .role(UserRole.IT_ADMIN)
                .department("IT")
                .status(UserStatus.ACTIVE)
                .build();
    }

    private User createEmployee(Long id, String realName) {
        return User.builder()
                .id(id)
                .username("emp" + id)
                .realName(realName)
                .role(UserRole.EMPLOYEE)
                .department("Tech")
                .status(UserStatus.ACTIVE)
                .build();
    }

    private Asset createAsset(Long id, String assetCode, String brand, String model,
                              String department, User currentUser, AssetStatus status,
                              LocalDate registeredDate, LocalDate warrantyEndDate) {
        return Asset.builder()
                .id(id)
                .assetCode(assetCode)
                .assetType(AssetType.DESKTOP)
                .brand(brand)
                .model(model)
                .specCpu("i7-10700")
                .specMemory("16GB")
                .specDisk("512GB SSD")
                .department(department)
                .currentUser(currentUser)
                .status(status)
                .registeredBy(createITAdmin())
                .registeredDate(registeredDate)
                .warrantyEndDate(warrantyEndDate)
                .build();
    }

    @Test
    void testSearchAssets_ByKeywordMatchingAssetCode() {
        User admin = createITAdmin();
        Asset asset = createAsset(1L, "PC-202607-001", "Dell", "OptiPlex 7080",
                "Tech", admin, AssetStatus.ASSIGNED,
                LocalDate.of(2026, 1, 15), LocalDate.of(2028, 1, 15));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Asset> assetPage = new PageImpl<>(List.of(asset));
        when(assetRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(assetPage);

        Page<SearchResultDTO> result = searchService.searchAssets(
                "PC-202607", null, null, null,
                pageable, 1L, "IT_ADMIN");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("PC-202607-001", result.getContent().get(0).getAssetCode());
        assertEquals("Dell", result.getContent().get(0).getBrand());
        verify(assetRepository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void testSearchAssets_ByKeywordFuzzyMatchingBrand() {
        User admin = createITAdmin();
        Asset asset = createAsset(1L, "PC-202607-002", "HP", "EliteDesk 800",
                "Tech", admin, AssetStatus.ASSIGNED,
                LocalDate.of(2026, 2, 10), LocalDate.of(2029, 2, 10));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Asset> assetPage = new PageImpl<>(List.of(asset));
        when(assetRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(assetPage);

        Page<SearchResultDTO> result = searchService.searchAssets(
                "hp", null, null, null,
                pageable, 1L, "IT_ADMIN");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("HP", result.getContent().get(0).getBrand());
    }

    @Test
    void testSearchAssets_EmployeeOnlySeesOwnAssets() {
        User employee = createEmployee(2L, "zhangsan");

        Asset ownAsset = createAsset(1L, "PC-202607-003", "Dell", "Latitude 5420",
                "Tech", employee, AssetStatus.ASSIGNED,
                LocalDate.of(2026, 3, 1), LocalDate.of(2028, 3, 1));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Asset> filteredPage = new PageImpl<>(List.of(ownAsset));
        when(assetRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(filteredPage);

        Page<SearchResultDTO> result = searchService.searchAssets(
                null, null, null, null,
                pageable, 2L, "EMPLOYEE");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("PC-202607-003", result.getContent().get(0).getAssetCode());
        assertEquals("zhangsan", result.getContent().get(0).getCurrentUserName());
    }

    @Test
    void testSearchAssets_ITAdminSeesAllAssets() {
        User admin = createITAdmin();
        User employee1 = createEmployee(2L, "zhangsan");
        User employee2 = createEmployee(3L, "lisi");

        Asset asset1 = createAsset(1L, "PC-202607-005", "Dell", "OptiPlex 7080",
                "Tech", employee1, AssetStatus.ASSIGNED,
                LocalDate.of(2026, 1, 10), LocalDate.of(2028, 1, 10));
        Asset asset2 = createAsset(2L, "PC-202607-006", "HP", "EliteBook 840",
                "Finance", employee2, AssetStatus.ASSIGNED,
                LocalDate.of(2026, 2, 20), LocalDate.of(2029, 2, 20));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Asset> assetPage = new PageImpl<>(List.of(asset1, asset2));
        when(assetRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(assetPage);

        Page<SearchResultDTO> result = searchService.searchAssets(
                null, null, null, null,
                pageable, 1L, "IT_ADMIN");

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
    }

    @Test
    void testSearchAssets_FilterByWarrantyEndDate() {
        User admin = createITAdmin();

        Asset assetWithLongWarranty = createAsset(1L, "PC-202607-007", "Dell", "OptiPlex 7080",
                "Tech", admin, AssetStatus.ASSIGNED,
                LocalDate.of(2026, 1, 15), LocalDate.of(2028, 1, 15));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Asset> filteredPage = new PageImpl<>(List.of(assetWithLongWarranty));
        when(assetRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(filteredPage);

        Page<SearchResultDTO> result = searchService.searchAssets(
                null, LocalDate.of(2027, 1, 1), null, null,
                pageable, 1L, "IT_ADMIN");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("PC-202607-007", result.getContent().get(0).getAssetCode());
        assertEquals(LocalDate.of(2028, 1, 15), result.getContent().get(0).getWarrantyEndDate());
    }

    @Test
    void testSearchAssets_FilterByRegisteredDateRange() {
        User admin = createITAdmin();

        Asset asset1 = createAsset(1L, "PC-202607-009", "Dell", "OptiPlex 7080",
                "Tech", admin, AssetStatus.ASSIGNED,
                LocalDate.of(2026, 3, 1), LocalDate.of(2028, 3, 1));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Asset> filteredPage = new PageImpl<>(List.of(asset1));
        when(assetRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(filteredPage);

        Page<SearchResultDTO> result = searchService.searchAssets(
                null, null,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 4, 1),
                pageable, 1L, "IT_ADMIN");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("PC-202607-009", result.getContent().get(0).getAssetCode());
        assertEquals(LocalDate.of(2026, 3, 1), result.getContent().get(0).getRegisteredDate());
    }
}
