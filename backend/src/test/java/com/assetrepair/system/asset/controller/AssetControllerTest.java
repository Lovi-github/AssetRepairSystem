package com.assetrepair.system.asset.controller;

import com.assetrepair.system.asset.dto.*;
import com.assetrepair.system.asset.service.AssetService;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.config.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AssetController.class)
@AutoConfigureMockMvc(addFilters = false)
class AssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AssetService assetService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
    }

    @Test
    void testList_Success() throws Exception {
        AssetListResponse item = AssetListResponse.builder()
                .id(1L)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredByName("管理员")
                .registeredDate(LocalDate.now())
                .build();

        Page<AssetListResponse> page = new PageImpl<>(
                List.of(item), PageRequest.of(0, 10), 1);

        when(assetService.list(any(), any(), any(), any(), any(),
                any(), anyLong())).thenReturn(page);

        mockMvc.perform(get("/api/assets")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].assetCode").value("PC-202607-001"))
                .andExpect(jsonPath("$.data.content[0].brand").value("Dell"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void testGetById_Success() throws Exception {
        AssetDetailResponse detail = AssetDetailResponse.builder()
                .id(1L)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredBy(new AssetDetailResponse.RegisteredByInfo(1L, "管理员"))
                .registeredDate(LocalDate.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .repairRecords(List.of())
                .changeHistories(List.of())
                .build();

        when(assetService.getById(eq(1L), anyLong())).thenReturn(detail);

        mockMvc.perform(get("/api/assets/1")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.assetCode").value("PC-202607-001"))
                .andExpect(jsonPath("$.data.brand").value("Dell"))
                .andExpect(jsonPath("$.data.registeredBy.realName").value("管理员"));
    }

    @Test
    void testCreate_Success() throws Exception {
        AssetCreateRequest request = AssetCreateRequest.builder()
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .specCpu("i7-10700")
                .specMemory("16GB")
                .specDisk("512GB SSD")
                .build();

        AssetListResponse response = AssetListResponse.builder()
                .id(1L)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .status(AssetStatus.IN_STOCK)
                .registeredByName("管理员")
                .registeredDate(LocalDate.now())
                .build();

        when(assetService.create(any(AssetCreateRequest.class), anyLong())).thenReturn(response);

        mockMvc.perform(post("/api/assets")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("资产入库成功"))
                .andExpect(jsonPath("$.data.assetCode").value("PC-202607-001"))
                .andExpect(jsonPath("$.data.brand").value("Dell"));
    }

    @Test
    void testCreate_ValidationFailure_MissingRequiredFields() throws Exception {
        AssetCreateRequest request = AssetCreateRequest.builder()
                .assetType(AssetType.DESKTOP)
                .build();

        mockMvc.perform(post("/api/assets")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数校验失败"));
    }

    @Test
    void testGetById_NotFound() throws Exception {
        when(assetService.getById(eq(999L), anyLong()))
                .thenThrow(new BusinessException("资产不存在"));

        mockMvc.perform(get("/api/assets/999")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("资产不存在"));
    }

    @Test
    void testCreate_WithoutAssetType_ValidationFailure() throws Exception {
        String invalidJson = "{\"model\":\"TestModel\"}";

        mockMvc.perform(post("/api/assets")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
}
