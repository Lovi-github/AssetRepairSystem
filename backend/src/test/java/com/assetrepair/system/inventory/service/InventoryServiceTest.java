package com.assetrepair.system.inventory.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.InventorySource;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.inventory.dto.InventoryCreateRequest;
import com.assetrepair.system.inventory.dto.InventoryResponse;
import com.assetrepair.system.inventory.dto.InventoryUpdateRequest;
import com.assetrepair.system.inventory.entity.InventoryItem;
import com.assetrepair.system.inventory.repository.InventoryItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private User createUser(Long id, String realName, UserRole role) {
        return User.builder()
                .id(id)
                .username("user" + id)
                .realName(realName)
                .role(role)
                .department("IT部")
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private InventoryItem createItem(Long id, ComponentType componentType, String brand,
                                      String model, String spec, int quantity,
                                      InventorySource source, User registeredBy) {
        return InventoryItem.builder()
                .id(id)
                .componentType(componentType)
                .brand(brand)
                .model(model)
                .spec(spec)
                .quantity(quantity)
                .source(source)
                .registeredBy(registeredBy)
                .remark(null)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreate_Success() {
        User admin = createUser(1L, "管理员", UserRole.IT_ADMIN);
        InventoryCreateRequest request = InventoryCreateRequest.builder()
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("16GB 3200MHz")
                .quantity(10)
                .source(InventorySource.PURCHASED)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));

        InventoryItem savedItem = createItem(1L, ComponentType.MEMORY, "Samsung",
                "DDR4-3200", "16GB 3200MHz", 10, InventorySource.PURCHASED, admin);
        when(inventoryItemRepository.save(any(InventoryItem.class))).thenReturn(savedItem);

        InventoryResponse result = inventoryService.create(request, 1L);

        assertNotNull(result);
        assertEquals(ComponentType.MEMORY, result.getComponentType());
        assertEquals("Samsung", result.getBrand());
        assertEquals("DDR4-3200", result.getModel());
        assertEquals("16GB 3200MHz", result.getSpec());
        assertEquals(10, result.getQuantity());
        assertEquals(InventorySource.PURCHASED, result.getSource());
        assertNotNull(result.getRegisteredBy());
        assertEquals("管理员", result.getRegisteredBy().getRealName());

        ArgumentCaptor<InventoryItem> captor = ArgumentCaptor.forClass(InventoryItem.class);
        verify(inventoryItemRepository).save(captor.capture());
        InventoryItem captured = captor.getValue();
        assertEquals(ComponentType.MEMORY, captured.getComponentType());
        assertEquals(InventorySource.PURCHASED, captured.getSource());
    }

    @Test
    void testCreate_UserNotFound_ThrowsException() {
        InventoryCreateRequest request = InventoryCreateRequest.builder()
                .componentType(ComponentType.KEYBOARD)
                .brand("Logitech")
                .model("MK270")
                .spec("无线键鼠套装")
                .quantity(5)
                .source(InventorySource.PURCHASED)
                .build();

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> inventoryService.create(request, 999L));
        assertEquals(400, exception.getCode());
        assertEquals("用户不存在", exception.getMessage());
        verify(inventoryItemRepository, never()).save(any());
    }

    @Test
    void testUpdate_Success() {
        User admin = createUser(1L, "管理员", UserRole.IT_ADMIN);
        InventoryItem existingItem = createItem(1L, ComponentType.DISK, "Samsung",
                "870 EVO", "1TB SATA SSD", 5, InventorySource.PURCHASED, admin);

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(existingItem));
        when(inventoryItemRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .quantity(20)
                .remark("补货")
                .build();

        InventoryResponse result = inventoryService.update(1L, request);

        assertNotNull(result);
        assertEquals(20, result.getQuantity());
        assertEquals("补货", result.getRemark());
        assertEquals("Samsung", result.getBrand());
        assertEquals("870 EVO", result.getModel());

        verify(inventoryItemRepository).save(any(InventoryItem.class));
    }

    @Test
    void testUpdate_ItemNotFound_ThrowsException() {
        when(inventoryItemRepository.findById(999L)).thenReturn(Optional.empty());

        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .quantity(10)
                .build();

        BusinessException exception = assertThrows(BusinessException.class,
                () -> inventoryService.update(999L, request));
        assertEquals(400, exception.getCode());
        assertEquals("库存项不存在", exception.getMessage());
        verify(inventoryItemRepository, never()).save(any());
    }

    @Test
    void testList_WithComponentTypeFilter() {
        User admin = createUser(1L, "管理员", UserRole.IT_ADMIN);
        Pageable pageable = PageRequest.of(0, 10);

        InventoryItem item = createItem(1L, ComponentType.CPU, "Intel",
                "i7-12700", "2.1GHz", 2, InventorySource.PURCHASED, admin);
        Page<InventoryItem> itemPage = new PageImpl<>(List.of(item));

        when(inventoryItemRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(itemPage);

        Page<InventoryResponse> result = inventoryService.list(
                ComponentType.CPU, null, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(ComponentType.CPU, result.getContent().get(0).getComponentType());
    }

    @Test
    void testList_KeywordSearch() {
        User admin = createUser(1L, "管理员", UserRole.IT_ADMIN);
        Pageable pageable = PageRequest.of(0, 10);

        InventoryItem item1 = createItem(1L, ComponentType.MEMORY, "Samsung",
                "DDR4-3200", "16GB", 5, InventorySource.PURCHASED, admin);
        InventoryItem item2 = createItem(2L, ComponentType.MEMORY, "Kingston",
                "DDR4-2666", "8GB", 3, InventorySource.PURCHASED, admin);

        Page<InventoryItem> itemPage = new PageImpl<>(List.of(item1, item2));
        when(inventoryItemRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(itemPage);

        Page<InventoryResponse> result = inventoryService.list(
                null, "Samsung", null, pageable);

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
    }

    @Test
    void testGetTransactions_Success() {
        User admin = createUser(1L, "管理员", UserRole.IT_ADMIN);
        InventoryItem item = createItem(1L, ComponentType.MOUSE, "Logitech",
                "G502", "HERO Sensor", 15, InventorySource.PURCHASED, admin);

        when(inventoryItemRepository.findById(1L)).thenReturn(Optional.of(item));

        InventoryResponse result = inventoryService.getTransactions(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(ComponentType.MOUSE, result.getComponentType());
        assertEquals("Logitech", result.getBrand());
        assertEquals(15, result.getQuantity());
    }

    @Test
    void testGetTransactions_ItemNotFound_ThrowsException() {
        when(inventoryItemRepository.findById(999L)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> inventoryService.getTransactions(999L));
        assertEquals(400, exception.getCode());
        assertEquals("库存项不存在", exception.getMessage());
    }

    @Test
    void testDeductInventory_DecreasesQuantity() {
        User admin = createUser(1L, "管理员", UserRole.IT_ADMIN);
        InventoryItem item = createItem(1L, ComponentType.DISK, "Samsung",
                "870 EVO", "1TB SATA SSD", 5, InventorySource.PURCHASED, admin);

        when(inventoryItemRepository.findAll(any(Specification.class)))
                .thenReturn(List.of(item));
        when(inventoryItemRepository.save(any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        inventoryService.deductInventory(ComponentType.DISK, "1TB SATA SSD");

        assertEquals(4, item.getQuantity());
        verify(inventoryItemRepository).save(item);
    }

    @Test
    void testAddRecycledItem_Success() {
        User admin = createUser(1L, "管理员", UserRole.IT_ADMIN);
        Asset sourceAsset = Asset.builder()
                .id(10L)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(assetRepository.findById(10L)).thenReturn(Optional.of(sourceAsset));

        InventoryItem savedItem = InventoryItem.builder()
                .id(100L)
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("8GB 3200MHz")
                .quantity(1)
                .source(InventorySource.RECYCLED)
                .sourceAsset(sourceAsset)
                .registeredBy(admin)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(inventoryItemRepository.save(any(InventoryItem.class))).thenReturn(savedItem);

        InventoryResponse result = inventoryService.addRecycledItem(
                ComponentType.MEMORY, "Samsung", "DDR4-3200", "8GB 3200MHz",
                10L, 1L);

        assertNotNull(result);
        assertEquals(InventorySource.RECYCLED, result.getSource());
        assertEquals(1, result.getQuantity());
        assertNotNull(result.getSourceAsset());
        assertEquals(10L, result.getSourceAsset().getId());
        assertEquals("PC-202607-001", result.getSourceAsset().getAssetCode());

        ArgumentCaptor<InventoryItem> captor = ArgumentCaptor.forClass(InventoryItem.class);
        verify(inventoryItemRepository).save(captor.capture());
        assertEquals(InventorySource.RECYCLED, captor.getValue().getSource());
    }
}
