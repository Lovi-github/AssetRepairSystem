package com.assetrepair.system.history.controller;

import com.assetrepair.system.common.enums.ChangeType;
import com.assetrepair.system.history.entity.ChangeHistory;
import com.assetrepair.system.history.service.HistoryService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HistoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class HistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HistoryService historyService;

    private ChangeHistory createHistory(Long id, Long assetId, ChangeType type,
                                        String content, String operatorName, LocalDateTime time) {
        return ChangeHistory.builder()
                .id(id)
                .changeType(type)
                .changeContent(content)
                .operationTime(time)
                .build();
    }

    @Test
    void testGetByAssetId_Success() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        ChangeHistory h1 = createHistory(1L, 1L, ChangeType.STOCK_IN,
                "资产入库：PC-202607-001", "管理员", now.minusDays(2));
        ChangeHistory h2 = createHistory(2L, 1L, ChangeType.ASSIGN,
                "资产发放", "管理员", now.minusDays(1));

        when(historyService.getByAssetId(1L)).thenReturn(List.of(h2, h1));

        mockMvc.perform(get("/api/history/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data[0].id").value(2))
                .andExpect(jsonPath("$.data[0].changeType").value("ASSIGN"))
                .andExpect(jsonPath("$.data[0].changeContent").value("资产发放"))
                .andExpect(jsonPath("$.data[1].id").value(1))
                .andExpect(jsonPath("$.data[1].changeType").value("STOCK_IN"))
                .andExpect(jsonPath("$.data[1].changeContent").value("资产入库：PC-202607-001"));
    }

    @Test
    void testGetByAssetId_EmptyList() throws Exception {
        when(historyService.getByAssetId(999L)).thenReturn(List.of());

        mockMvc.perform(get("/api/history/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void testGetByAssetId_MultipleTypes() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        ChangeHistory h1 = createHistory(1L, 1L, ChangeType.STOCK_IN,
                "资产入库", "管理员", now.minusDays(5));
        ChangeHistory h2 = createHistory(2L, 1L, ChangeType.REPAIR,
                "维修记录", "技术员", now.minusDays(3));
        ChangeHistory h3 = createHistory(3L, 1L, ChangeType.SCRAPPED,
                "资产报废", "管理员", now.minusDays(1));

        when(historyService.getByAssetId(1L)).thenReturn(List.of(h3, h2, h1));

        mockMvc.perform(get("/api/history/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].changeType").value("SCRAPPED"))
                .andExpect(jsonPath("$.data[1].changeType").value("REPAIR"))
                .andExpect(jsonPath("$.data[2].changeType").value("STOCK_IN"));
    }
}
