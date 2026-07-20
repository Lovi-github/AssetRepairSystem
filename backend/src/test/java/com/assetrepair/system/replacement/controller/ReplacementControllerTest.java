package com.assetrepair.system.replacement.controller;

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
