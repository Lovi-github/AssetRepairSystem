package com.assetrepair.system.history.controller;

import com.assetrepair.system.asset.entity.Asset;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.ChangeType;
import com.assetrepair.system.history.entity.ChangeHistory;
import com.assetrepair.system.history.service.HistoryService;
import com.assetrepair.system.config.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HistoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class HistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HistoryService historyService;
    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void shouldGetChangeHistory() throws Exception {
        Asset asset = Asset.builder().id(1L).assetCode("PC-001").build();
        User operator = User.builder().id(1L).realName("管理员").build();

        ChangeHistory h1 = ChangeHistory.builder()
                .id(1L).asset(asset).changeType(ChangeType.STOCK_IN)
                .changeContent("资产入库").operator(operator)
                .operationTime(LocalDateTime.of(2026, 7, 15, 9, 0)).build();
        ChangeHistory h2 = ChangeHistory.builder()
                .id(2L).asset(asset).changeType(ChangeType.ASSIGN)
                .changeContent("发放给张三").operator(operator)
                .operationTime(LocalDateTime.of(2026, 7, 16, 10, 0)).build();

        when(historyService.getByAssetId(1L)).thenReturn(List.of(h2, h1));

        mockMvc.perform(get("/api/history/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].changeType").value("ASSIGN"))
                .andExpect(jsonPath("$.data[1].changeType").value("STOCK_IN"));
    }

    @Test
    void shouldReturnEmptyWhenNoHistory() throws Exception {
        when(historyService.getByAssetId(99L)).thenReturn(List.of());

        mockMvc.perform(get("/api/history/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
