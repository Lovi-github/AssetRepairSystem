import os

base = r"d:\Documents\code_hub\Active_AI_Projects\AssetRepairSystem_cc\backend"

service_test = """package com.assetrepair.system.replacement.service;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.asset.repository.AssetRepository;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.DisposalType;
import com.assetrepair.system.common.enums.InventorySource;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.inventory.entity.InventoryItem;
import com.assetrepair.system.inventory.repository.InventoryItemRepository;
import com.assetrepair.system.replacement.dto.ReplacementCreateRequest;
import com.assetrepair.system.replacement.dto.ReplacementResponse;
import com.assetrepair.system.replacement.entity.ReplacementRecord;
import com.assetrepair.system.replacement.repository.ReplacementRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReplacementServiceTest {

    @Mock
    private AssetRepository assetRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ReplacementRecordRepository replacementRecordRepository;
    @Mock
    private InventoryItemRepository inventoryItemRepository;
    @InjectMocks
    private ReplacementService replacementService;

    private User createOperator() {
        return User.builder().id(1L).username("admin").realName("admin")
                .role(UserRole.IT_ADMIN).department("IT").status(UserStatus.ACTIVE).build();
    }

    private Asset createAsset() {
        return Asset.builder().id(1L).assetCode("PC-001").assetType(AssetType.DESKTOP)
                .brand("Dell").model("OptiPlex").specCpu("i7-10700")
                .specMemory("16GB DDR4").specDisk("512GB SSD")
                .specMotherboard("B460").specGpu("GTX 1650")
                .status(AssetStatus.ASSIGNED).registeredBy(createOperator())
                .registeredDate(LocalDate.now()).build();
    }

    @Test
    void testCreate_ReplaceMemory_UpdatesSpecMemory() {
        User op = createOperator();
        Asset asset = createAsset();
        ReplacementCreateRequest req = ReplacementCreateRequest.builder().assetId(1L)
                .oldComponent("old memory 8GB").newComponent("new memory 32GB")
                .disposal(DisposalType.SCRAPPED).build();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(1L)).thenReturn(Optional.of(op));
        ReplacementRecord rec = ReplacementRecord.builder().id(1L).asset(asset)
                .oldComponent("old memory 8GB").newComponent("new memory 32GB")
                .disposal(DisposalType.SCRAPPED).operator(op)
                .operationTime(LocalDateTime.now()).build();
        when(replacementRecordRepository.save(any(ReplacementRecord.class))).thenReturn(rec);

        ReplacementResponse resp = replacementService.create(req, 1L);
        assertNotNull(resp);
        assertEquals("new memory 32GB", resp.getNewComponent());
        ArgumentCaptor<Asset> captor = ArgumentCaptor.forClass(Asset.class);
        verify(assetRepository).save(captor.capture());
        assertEquals("new memory 32GB", captor.getValue().getSpecMemory());
        assertEquals("i7-10700", captor.getValue().getSpecCpu());
        assertEquals("512GB SSD", captor.getValue().getSpecDisk());
        verify(inventoryItemRepository, never()).save(any());
    }

    @Test
    void testCreate_ReplaceDisk_UpdatesSpecDisk() {
        User op = createOperator();
        Asset asset = createAsset();
        ReplacementCreateRequest req = ReplacementCreateRequest.builder().assetId(1L)
                .oldComponent("old HDD 256GB").newComponent("new SSD 1TB")
                .disposal(DisposalType.SCRAPPED).build();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(1L)).thenReturn(Optional.of(op));
        when(replacementRecordRepository.save(any())).thenReturn(
                ReplacementRecord.builder().id(1L).asset(asset).operator(op)
                        .operationTime(LocalDateTime.now()).build());
        replacementService.create(req, 1L);
        ArgumentCaptor<Asset> captor = ArgumentCaptor.forClass(Asset.class);
        verify(assetRepository).save(captor.capture());
        assertEquals("new SSD 1TB", captor.getValue().getSpecDisk());
        assertEquals("16GB DDR4", captor.getValue().getSpecMemory());
    }

    @Test
    void testCreate_Recycled_CreatesInventoryItem() {
        User op = createOperator();
        Asset asset = createAsset();
        ReplacementCreateRequest req = ReplacementCreateRequest.builder().assetId(1L)
                .oldComponent("old CPU i5").newComponent("new CPU i7")
                .disposal(DisposalType.RECYCLED).build();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(1L)).thenReturn(Optional.of(op));
        InventoryItem invItem = InventoryItem.builder().id(100L)
                .componentType(ComponentType.CPU).source(InventorySource.RECYCLED)
                .sourceAsset(asset).quantity(1).registeredBy(op).build();
        when(inventoryItemRepository.save(any())).thenReturn(invItem);
        ReplacementRecord rec = ReplacementRecord.builder().id(1L).asset(asset)
                .disposal(DisposalType.RECYCLED).inventoryItem(invItem).operator(op)
                .operationTime(LocalDateTime.now()).build();
        when(replacementRecordRepository.save(any())).thenReturn(rec);

        ReplacementResponse resp = replacementService.create(req, 1L);
        assertNotNull(resp.getInventoryItemId());
        assertEquals(100L, resp.getInventoryItemId());
        verify(inventoryItemRepository).save(any());
    }

    @Test
    void testCreate_Scrapped_DoesNotCreateInventoryItem() {
        User op = createOperator();
        Asset asset = createAsset();
        ReplacementCreateRequest req = ReplacementCreateRequest.builder().assetId(1L)
                .oldComponent("old mem").newComponent("new mem")
                .disposal(DisposalType.SCRAPPED).build();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(1L)).thenReturn(Optional.of(op));
        ReplacementRecord rec = ReplacementRecord.builder().id(1L).asset(asset)
                .disposal(DisposalType.SCRAPPED).operator(op)
                .operationTime(LocalDateTime.now()).build();
        when(replacementRecordRepository.save(any())).thenReturn(rec);

        ReplacementResponse resp = replacementService.create(req, 1L);
        assertNull(resp.getInventoryItemId());
        verify(inventoryItemRepository, never()).save(any());
    }

    @Test
    void testCreate_AssetNotFound_ThrowsException() {
        ReplacementCreateRequest req = ReplacementCreateRequest.builder().assetId(999L)
                .oldComponent("old").newComponent("new")
                .disposal(DisposalType.SCRAPPED).build();
        when(assetRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> replacementService.create(req, 1L));
        verify(replacementRecordRepository, never()).save(any());
    }

    @Test
    void testCreate_ReplaceGpu_UpdatesSpecGpu() {
        User op = createOperator();
        Asset asset = createAsset();
        ReplacementCreateRequest req = ReplacementCreateRequest.builder().assetId(1L)
                .oldComponent("old GPU").newComponent("new GPU RTX 3060")
                .disposal(DisposalType.SCRAPPED).build();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(1L)).thenReturn(Optional.of(op));
        when(replacementRecordRepository.save(any())).thenReturn(
                ReplacementRecord.builder().id(1L).asset(asset).operator(op)
                        .operationTime(LocalDateTime.now()).build());
        replacementService.create(req, 1L);
        ArgumentCaptor<Asset> captor = ArgumentCaptor.forClass(Asset.class);
        verify(assetRepository).save(captor.capture());
        assertEquals("new GPU RTX 3060", captor.getValue().getSpecGpu());
    }

    @Test
    void testCreate_Keyboard_NoSpecUpdate() {
        User op = createOperator();
        Asset asset = createAsset();
        ReplacementCreateRequest req = ReplacementCreateRequest.builder().assetId(1L)
                .oldComponent("old keyboard").newComponent("new keyboard")
                .disposal(DisposalType.SCRAPPED).build();
        when(assetRepository.findById(1L)).thenReturn(Optional.of(asset));
        when(userRepository.findById(1L)).thenReturn(Optional.of(op));
        when(replacementRecordRepository.save(any())).thenReturn(
                ReplacementRecord.builder().id(1L).asset(asset).operator(op)
                        .operationTime(LocalDateTime.now()).build());
        replacementService.create(req, 1L);
        ArgumentCaptor<Asset> captor = ArgumentCaptor.forClass(Asset.class);
        verify(assetRepository).save(captor.capture());
        assertEquals("16GB DDR4", captor.getValue().getSpecMemory());
        assertEquals("512GB SSD", captor.getValue().getSpecDisk());
    }

    @Test
    void testGetByAssetId_ReturnsHistory() {
        Asset asset = createAsset();
        User op = createOperator();
        ReplacementRecord r1 = ReplacementRecord.builder().id(2L).asset(asset)
                .oldComponent("old mem").newComponent("new mem")
                .disposal(DisposalType.SCRAPPED).operator(op)
                .operationTime(LocalDateTime.now()).build();
        ReplacementRecord r2 = ReplacementRecord.builder().id(1L).asset(asset)
                .oldComponent("old CPU").newComponent("new CPU")
                .disposal(DisposalType.RECYCLED).operator(op)
                .operationTime(LocalDateTime.now().minusDays(1)).build();
        when(replacementRecordRepository.findByAssetIdOrderByOperationTimeDesc(1L))
                .thenReturn(List.of(r1, r2));
        List<ReplacementResponse> list = replacementService.getByAssetId(1L);
        assertEquals(2, list.size());
        assertEquals("new mem", list.get(0).getNewComponent());
        assertEquals("new CPU", list.get(1).getNewComponent());
    }
}
"""

controller_test = """package com.assetrepair.system.replacement.controller;

import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.DisposalType;
import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.replacement.dto.ReplacementCreateRequest;
import com.assetrepair.system.replacement.dto.ReplacementResponse;
import com.assetrepair.system.replacement.service.ReplacementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReplacementController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReplacementControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ReplacementService replacementService;
    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
    }

    @Test
    void testCreate_Success() throws Exception {
        ReplacementCreateRequest req = ReplacementCreateRequest.builder()
                .assetId(1L).oldComponent("old mem").newComponent("new mem")
                .disposal(DisposalType.SCRAPPED).build();
        ReplacementResponse resp = ReplacementResponse.builder().id(1L)
                .asset(new ReplacementResponse.AssetInfo(1L, "PC-001"))
                .oldComponent("old mem").newComponent("new mem")
                .disposal(DisposalType.SCRAPPED)
                .operator(new ReplacementResponse.OperatorInfo(1L, "admin"))
                .operationTime(LocalDateTime.now()).build();
        when(replacementService.create(any(ReplacementCreateRequest.class), anyLong()))
                .thenReturn(resp);
        mockMvc.perform(post("/api/replacements")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("替换记录创建成功"))
                .andExpect(jsonPath("$.data.newComponent").value("new mem"));
    }

    @Test
    void testCreate_ValidationFailure() throws Exception {
        ReplacementCreateRequest req = ReplacementCreateRequest.builder()
                .assetId(null).oldComponent("").newComponent("").disposal(null).build();
        mockMvc.perform(post("/api/replacements")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数校验失败"));
    }

    @Test
    void testGetByAssetId_Success() throws Exception {
        ReplacementResponse r1 = ReplacementResponse.builder().id(2L)
                .asset(new ReplacementResponse.AssetInfo(1L, "PC-001"))
                .newComponent("new mem").disposal(DisposalType.SCRAPPED)
                .operator(new ReplacementResponse.OperatorInfo(1L, "admin"))
                .operationTime(LocalDateTime.now()).build();
        ReplacementResponse r2 = ReplacementResponse.builder().id(1L)
                .asset(new ReplacementResponse.AssetInfo(1L, "PC-001"))
                .newComponent("new CPU").disposal(DisposalType.RECYCLED)
                .inventoryItemId(100L)
                .operator(new ReplacementResponse.OperatorInfo(1L, "admin"))
                .operationTime(LocalDateTime.now().minusDays(1)).build();
        when(replacementService.getByAssetId(1L)).thenReturn(List.of(r1, r2));
        mockMvc.perform(get("/api/replacements/1")
                .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(2))
                .andExpect(jsonPath("$.data[0].newComponent").value("new mem"))
                .andExpect(jsonPath("$.data[1].id").value(1))
                .andExpect(jsonPath("$.data[1].disposal").value("RECYCLED"))
                .andExpect(jsonPath("$.data[1].inventoryItemId").value(100));
    }

    @Test
    void testGetByAssetId_NotFound() throws Exception {
        when(replacementService.getByAssetId(999L))
                .thenThrow(new BusinessException("资产不存在"));
        mockMvc.perform(get("/api/replacements/999")
                .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("资产不存在"));
    }
}
"""

# Create service test
service_path = os.path.join(base, "src", "test", "java", "com", "assetrepair", "system", "replacement", "service", "ReplacementServiceTest.java")
os.makedirs(os.path.dirname(service_path), exist_ok=True)
with open(service_path, "w", encoding="utf-8") as f:
    f.write(service_test)
print(f"Created: {service_path}")

# Create controller test
controller_path = os.path.join(base, "src", "test", "java", "com", "assetrepair", "system", "replacement", "controller", "ReplacementControllerTest.java")
os.makedirs(os.path.dirname(controller_path), exist_ok=True)
with open(controller_path, "w", encoding="utf-8") as f:
    f.write(controller_test)
print(f"Created: {controller_path}")
