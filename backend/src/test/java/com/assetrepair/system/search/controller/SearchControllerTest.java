package com.assetrepair.system.search.controller;

import com.assetrepair.system.common.enums.AssetStatus;
import com.assetrepair.system.common.enums.AssetType;
import com.assetrepair.system.config.JwtTokenProvider;
import com.assetrepair.system.search.dto.SearchResultDTO;
import com.assetrepair.system.search.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SearchController.class)
@AutoConfigureMockMvc(addFilters = false)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchService searchService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
        when(jwtTokenProvider.getRoleFromToken(anyString())).thenReturn("IT_ADMIN");
    }

    @Test
    void testSearchAssets_Success() throws Exception {
        SearchResultDTO item = SearchResultDTO.builder()
                .id(1L)
                .assetCode("PC-202607-001")
                .assetType(AssetType.DESKTOP)
                .brand("Dell")
                .model("OptiPlex 7080")
                .specCpu("i7-10700")
                .specMemory("16GB")
                .specDisk("512GB SSD")
                .department("Tech")
                .currentUserName("zhangsan")
                .status(AssetStatus.ASSIGNED)
                .registeredDate(LocalDate.of(2026, 1, 15))
                .warrantyEndDate(LocalDate.of(2028, 1, 15))
                .build();

        Page<SearchResultDTO> page = new PageImpl<>(
                List.of(item), PageRequest.of(0, 10), 1);

        when(searchService.searchAssets(any(), any(), any(), any(),
                any(), anyLong(), anyString())).thenReturn(page);

        mockMvc.perform(get("/api/search/assets")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].assetCode").value("PC-202607-001"))
                .andExpect(jsonPath("$.data.content[0].brand").value("Dell"))
                .andExpect(jsonPath("$.data.content[0].currentUserName").value("zhangsan"))
                .andExpect(jsonPath("$.data.content[0].department").value("Tech"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void testSearchAssets_WithKeywordFilter() throws Exception {
        SearchResultDTO item = SearchResultDTO.builder()
                .id(2L)
                .assetCode("PC-202607-002")
                .assetType(AssetType.DESKTOP)
                .brand("HP")
                .model("EliteDesk 800")
                .specCpu("i5-10500")
                .specMemory("8GB")
                .specDisk("256GB SSD")
                .department("Finance")
                .currentUserName("lisi")
                .status(AssetStatus.ASSIGNED)
                .registeredDate(LocalDate.of(2026, 2, 10))
                .warrantyEndDate(LocalDate.of(2028, 2, 10))
                .build();

        Page<SearchResultDTO> page = new PageImpl<>(
                List.of(item), PageRequest.of(0, 10), 1);

        when(searchService.searchAssets(eq("HP"), any(), any(), any(),
                any(), anyLong(), anyString())).thenReturn(page);

        mockMvc.perform(get("/api/search/assets")
                        .param("keyword", "HP")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].assetCode").value("PC-202607-002"))
                .andExpect(jsonPath("$.data.content[0].brand").value("HP"))
                .andExpect(jsonPath("$.data.content[0].currentUserName").value("lisi"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }
}
