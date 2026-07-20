package com.assetrepair.system.repair.controller;

import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.repair.dto.RepairCreateRequest;
import com.assetrepair.system.repair.dto.RepairResponse;
import com.assetrepair.system.repair.service.RepairService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RepairController.class)
@AutoConfigureMockMvc(addFilters = false)
class RepairControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private RepairService repairService;
    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void shouldCreateRepair() throws Exception {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
        when(repairService.create(any(RepairCreateRequest.class)))
                .thenReturn(RepairResponse.builder().id(1L)
                        .asset(new RepairResponse.AssetInfo(1L, "PC-001"))
                        .faultDescription("蓝屏").repairContent("修复").repairPerson("王五")
                        .repairDate(LocalDate.of(2026,7,15)).repairResult("已修复").build());

        RepairCreateRequest req = new RepairCreateRequest();
        req.setAssetId(1L); req.setFaultDescription("蓝屏"); req.setRepairContent("修复");
        req.setRepairPerson("王五"); req.setRepairDate(LocalDate.of(2026,7,15));
        req.setRepairResult("已修复");

        mockMvc.perform(post("/api/repairs")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void shouldRejectMissingRequiredFields() throws Exception {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);

        RepairCreateRequest req = new RepairCreateRequest();

        mockMvc.perform(post("/api/repairs")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldListRepairs() throws Exception {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
        Page<RepairResponse> page = new PageImpl<>(List.of(
                RepairResponse.builder().id(1L).faultDescription("故障1").repairPerson("张三").build()
        ));
        when(repairService.list(isNull(), isNull(), isNull(), isNull(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/api/repairs/list")
                        .header("Authorization", "Bearer test-token")
                        .param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].id").value(1));
    }

    @Test
    void shouldGetByAssetId() throws Exception {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
        when(repairService.getByAssetId(1L)).thenReturn(List.of(
                RepairResponse.builder().id(1L).faultDescription("故障1").build()
        ));

        mockMvc.perform(get("/api/repairs/1")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1));
    }
}
