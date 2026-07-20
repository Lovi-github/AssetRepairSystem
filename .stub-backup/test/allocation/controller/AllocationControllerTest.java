package com.assetrepair.system.allocation.controller;

import com.assetrepair.system.allocation.dto.AllocationResponse;
import com.assetrepair.system.allocation.dto.AssignRequest;
import com.assetrepair.system.allocation.dto.ReturnRequest;
import com.assetrepair.system.allocation.service.AllocationService;
import com.assetrepair.system.common.enums.AllocationType;
import com.assetrepair.system.config.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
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

@WebMvcTest(AllocationController.class)
@AutoConfigureMockMvc(addFilters = false)
class AllocationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AllocationService allocationService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
    }

    @Test
    void testAssign_Success() throws Exception {
        AllocationResponse response = AllocationResponse.builder()
                .id(1L)
                .asset(new AllocationResponse.AssetInfo(1L, "PC-202607-001"))
                .user(new AllocationResponse.UserInfo(2L, "员工A"))
                .type(AllocationType.ASSIGN)
                .operationDate(LocalDate.of(2026, 7, 20))
                .handler(new AllocationResponse.UserInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        when(allocationService.assign(any(AssignRequest.class), anyLong())).thenReturn(response);

        AssignRequest request = AssignRequest.builder()
                .assetId(1L)
                .userId(2L)
                .assignDate(LocalDate.of(2026, 7, 20))
                .build();

        mockMvc.perform(post("/api/allocations/assign")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("资产发放成功"))
                .andExpect(jsonPath("$.data.type").value("ASSIGN"))
                .andExpect(jsonPath("$.data.asset.assetCode").value("PC-202607-001"));
    }

    @Test
    void testReturn_Success() throws Exception {
        AllocationResponse response = AllocationResponse.builder()
                .id(2L)
                .asset(new AllocationResponse.AssetInfo(1L, "PC-202607-001"))
                .user(new AllocationResponse.UserInfo(2L, "员工A"))
                .type(AllocationType.RETURN)
                .operationDate(LocalDate.of(2026, 7, 20))
                .handler(new AllocationResponse.UserInfo(1L, "管理员"))
                .remark("归还测试")
                .createdAt(LocalDateTime.now())
                .build();

        when(allocationService.returnAsset(any(ReturnRequest.class), anyLong())).thenReturn(response);

        ReturnRequest request = ReturnRequest.builder()
                .assetId(1L)
                .returnDate(LocalDate.of(2026, 7, 20))
                .remark("归还测试")
                .build();

        mockMvc.perform(post("/api/allocations/return")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("资产归还成功"))
                .andExpect(jsonPath("$.data.type").value("RETURN"))
                .andExpect(jsonPath("$.data.remark").value("归还测试"));
    }

    @Test
    void testGetPendingReclaims_Success() throws Exception {
        AllocationResponse item1 = AllocationResponse.builder()
                .asset(new AllocationResponse.AssetInfo(1L, "PC-202607-001"))
                .user(new AllocationResponse.UserInfo(2L, "员工A"))
                .type(AllocationType.RECLAIM)
                .build();

        AllocationResponse item2 = AllocationResponse.builder()
                .asset(new AllocationResponse.AssetInfo(2L, "PC-202607-002"))
                .user(new AllocationResponse.UserInfo(3L, "员工B"))
                .type(AllocationType.RECLAIM)
                .build();

        when(allocationService.getPendingReclaims()).thenReturn(List.of(item1, item2));

        mockMvc.perform(get("/api/allocations/pending")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].type").value("RECLAIM"));
    }

    @Test
    void testConfirmReclaim_Success() throws Exception {
        AllocationResponse response = AllocationResponse.builder()
                .id(3L)
                .asset(new AllocationResponse.AssetInfo(1L, "PC-202607-001"))
                .user(new AllocationResponse.UserInfo(2L, "员工A"))
                .type(AllocationType.RECLAIM)
                .operationDate(LocalDate.now())
                .handler(new AllocationResponse.UserInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        when(allocationService.confirmReclaim(eq(1L), anyLong())).thenReturn(response);

        mockMvc.perform(put("/api/allocations/1/confirm-reclaim")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("回收确认成功"))
                .andExpect(jsonPath("$.data.type").value("RECLAIM"));
    }

    @Test
    void testGetHistory_Success() throws Exception {
        AllocationResponse record1 = AllocationResponse.builder()
                .id(1L)
                .asset(new AllocationResponse.AssetInfo(1L, "PC-202607-001"))
                .user(new AllocationResponse.UserInfo(2L, "员工A"))
                .type(AllocationType.ASSIGN)
                .operationDate(LocalDate.of(2026, 7, 1))
                .handler(new AllocationResponse.UserInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        AllocationResponse record2 = AllocationResponse.builder()
                .id(2L)
                .asset(new AllocationResponse.AssetInfo(1L, "PC-202607-001"))
                .user(new AllocationResponse.UserInfo(2L, "员工A"))
                .type(AllocationType.RETURN)
                .operationDate(LocalDate.of(2026, 7, 15))
                .handler(new AllocationResponse.UserInfo(1L, "管理员"))
                .createdAt(LocalDateTime.now())
                .build();

        when(allocationService.getHistory(1L)).thenReturn(List.of(record2, record1));

        mockMvc.perform(get("/api/allocations/history/1")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].type").value("RETURN"))
                .andExpect(jsonPath("$.data[1].type").value("ASSIGN"));
    }

    @Test
    void testAssign_ValidationFailure_MissingFields() throws Exception {
        AssignRequest request = AssignRequest.builder()
                .assetId(1L)
                .build();

        mockMvc.perform(post("/api/allocations/assign")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数校验失败"));
    }
}
