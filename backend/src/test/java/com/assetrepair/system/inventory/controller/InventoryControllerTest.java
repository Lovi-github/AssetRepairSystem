package com.assetrepair.system.inventory.controller;

import com.assetrepair.system.common.enums.ComponentType;
import com.assetrepair.system.common.enums.InventorySource;
import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.inventory.dto.InventoryCreateRequest;
import com.assetrepair.system.inventory.dto.InventoryResponse;
import com.assetrepair.system.inventory.dto.InventoryUpdateRequest;
import com.assetrepair.system.inventory.service.InventoryService;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryService inventoryService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
    }

    @Test
    void testList_Success() throws Exception {
        InventoryResponse item = InventoryResponse.builder()
                .id(1L)
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("16GB 3200MHz")
                .quantity(10)
                .source(InventorySource.PURCHASED)
                .registeredBy(new InventoryResponse.RegisteredByInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        Page<InventoryResponse> page = new PageImpl<>(
                List.of(item), PageRequest.of(0, 10), 1);

        when(inventoryService.list(any(), any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/inventory")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].componentType").value("MEMORY"))
                .andExpect(jsonPath("$.data.content[0].brand").value("Samsung"))
                .andExpect(jsonPath("$.data.content[0].quantity").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void testList_WithFilters() throws Exception {
        InventoryResponse item = InventoryResponse.builder()
                .id(1L)
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("16GB 3200MHz")
                .quantity(5)
                .source(InventorySource.PURCHASED)
                .registeredBy(new InventoryResponse.RegisteredByInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        Page<InventoryResponse> page = new PageImpl<>(
                List.of(item), PageRequest.of(0, 10), 1);

        when(inventoryService.list(eq(ComponentType.MEMORY), eq("Samsung"),
                eq(InventorySource.PURCHASED), any())).thenReturn(page);

        mockMvc.perform(get("/api/inventory")
                        .param("componentType", "MEMORY")
                        .param("keyword", "Samsung")
                        .param("source", "PURCHASED")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].componentType").value("MEMORY"))
                .andExpect(jsonPath("$.data.content[0].brand").value("Samsung"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void testCreate_Success() throws Exception {
        InventoryCreateRequest request = InventoryCreateRequest.builder()
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("16GB 3200MHz")
                .quantity(10)
                .source(InventorySource.PURCHASED)
                .build();

        InventoryResponse response = InventoryResponse.builder()
                .id(1L)
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("16GB 3200MHz")
                .quantity(10)
                .source(InventorySource.PURCHASED)
                .registeredBy(new InventoryResponse.RegisteredByInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        when(inventoryService.create(any(InventoryCreateRequest.class), anyLong()))
                .thenReturn(response);

        mockMvc.perform(post("/api/inventory")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("入库成功"))
                .andExpect(jsonPath("$.data.componentType").value("MEMORY"))
                .andExpect(jsonPath("$.data.brand").value("Samsung"))
                .andExpect(jsonPath("$.data.quantity").value(10));
    }

    @Test
    void testCreate_ValidationFailure_MissingRequiredFields() throws Exception {
        InventoryCreateRequest request = InventoryCreateRequest.builder()
                .componentType(ComponentType.CPU)
                .build();

        mockMvc.perform(post("/api/inventory")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数校验失败"));
    }

    @Test
    void testUpdate_Success() throws Exception {
        InventoryUpdateRequest request = InventoryUpdateRequest.builder()
                .quantity(20)
                .remark("补货")
                .build();

        InventoryResponse response = InventoryResponse.builder()
                .id(1L)
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("16GB 3200MHz")
                .quantity(20)
                .source(InventorySource.PURCHASED)
                .registeredBy(new InventoryResponse.RegisteredByInfo(1L, "管理员"))
                .remark("补货")
                .createdAt(LocalDateTime.now())
                .build();

        when(inventoryService.update(eq(1L), any(InventoryUpdateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/inventory/1")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.quantity").value(20))
                .andExpect(jsonPath("$.data.remark").value("补货"));
    }

    @Test
    void testGetTransactions_Success() throws Exception {
        InventoryResponse response = InventoryResponse.builder()
                .id(1L)
                .componentType(ComponentType.MEMORY)
                .brand("Samsung")
                .model("DDR4-3200")
                .spec("16GB 3200MHz")
                .quantity(10)
                .source(InventorySource.PURCHASED)
                .registeredBy(new InventoryResponse.RegisteredByInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        when(inventoryService.getTransactions(eq(1L))).thenReturn(response);

        mockMvc.perform(get("/api/inventory/1/transactions")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.componentType").value("MEMORY"))
                .andExpect(jsonPath("$.data.quantity").value(10));
    }
}
