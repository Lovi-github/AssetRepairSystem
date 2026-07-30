package com.assetrepair.system.application.controller;

import com.assetrepair.system.application.dto.*;
import com.assetrepair.system.application.service.ApplicationService;
import com.assetrepair.system.common.enums.ApplicationStatus;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApplicationController.class)
@AutoConfigureMockMvc(addFilters = false)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService applicationService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.getUserIdFromToken(anyString())).thenReturn(1L);
    }

    @Test
    void testCreate_Success() throws Exception {
        ApplicationCreateRequest request = ApplicationCreateRequest.builder()
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB, 512GB SSD")
                .reason("工作需求")
                .build();

        ApplicationResponse response = ApplicationResponse.builder()
                .id(1L)
                .applicant(new ApplicationResponse.UserInfo(1L, "员工A"))
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB, 512GB SSD")
                .reason("工作需求")
                .status(ApplicationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(applicationService.create(any(ApplicationCreateRequest.class), anyLong())).thenReturn(response);

        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("申请提交成功"))
                .andExpect(jsonPath("$.data.brandRequested").value("Dell"))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void testCreate_ValidationFailure_MissingBrand() throws Exception {
        String invalidJson = "{\"specRequested\":\"i7, 16GB\"}";

        mockMvc.perform(post("/api/applications")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数校验失败"));
    }

    @Test
    void testGetMyApplications_Success() throws Exception {
        ApplicationResponse item = ApplicationResponse.builder()
                .id(1L)
                .applicant(new ApplicationResponse.UserInfo(1L, "员工A"))
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB")
                .status(ApplicationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Page<ApplicationResponse> page = new PageImpl<>(
                List.of(item), PageRequest.of(0, 10), 1);

        when(applicationService.getMyApplications(anyLong(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/applications/my")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].brandRequested").value("Dell"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void testGetPending_Success() throws Exception {
        ApplicationResponse item = ApplicationResponse.builder()
                .id(1L)
                .applicant(new ApplicationResponse.UserInfo(2L, "员工B"))
                .brandRequested("Lenovo")
                .specRequested("R7, 32GB, 1TB SSD")
                .status(ApplicationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Page<ApplicationResponse> page = new PageImpl<>(
                List.of(item), PageRequest.of(0, 10), 1);
        when(applicationService.getPendingByDept(anyLong(), any())).thenReturn(page);

        mockMvc.perform(get("/api/applications/pending")
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.content[0].brandRequested").value("Lenovo"))
                .andExpect(jsonPath("$.data.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void testApprove_Success() throws Exception {
        ApproveRequest request = ApproveRequest.builder()
                .approved(true)
                .comment("同意申请")
                .build();

        ApplicationResponse response = ApplicationResponse.builder()
                .id(1L)
                .applicant(new ApplicationResponse.UserInfo(1L, "员工A"))
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB")
                .status(ApplicationStatus.EXECUTING)
                .approver(new ApplicationResponse.UserInfo(2L, "领导"))
                .approveComment("同意申请")
                .approveDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();

        when(applicationService.approve(anyLong(), any(ApproveRequest.class), anyLong())).thenReturn(response);

        mockMvc.perform(put("/api/applications/1/approve")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("EXECUTING"))
                .andExpect(jsonPath("$.data.approveComment").value("同意申请"));
    }

    @Test
    void testApprove_ValidationFailure_MissingApproved() throws Exception {
        String invalidJson = "{\"comment\":\"同意\"}";

        mockMvc.perform(put("/api/applications/1/approve")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数校验失败"));
    }

    @Test
    void testExecute_Success() throws Exception {
        ExecuteRequest request = ExecuteRequest.builder()
                .assetId(10L)
                .build();

        ApplicationResponse response = ApplicationResponse.builder()
                .id(1L)
                .applicant(new ApplicationResponse.UserInfo(1L, "员工A"))
                .brandRequested("Dell")
                .specRequested("i7-10700, 16GB")
                .status(ApplicationStatus.COMPLETED)
                .itHandler(new ApplicationResponse.UserInfo(3L, "IT管理员"))
                .executeDate(LocalDateTime.now())
                .resultedAsset(new ApplicationResponse.AssetInfo(10L, "PC-202607-001"))
                .createdAt(LocalDateTime.now())
                .build();

        when(applicationService.execute(anyLong(), any(ExecuteRequest.class), anyLong())).thenReturn(response);

        mockMvc.perform(put("/api/applications/1/execute")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.resultedAsset.assetCode").value("PC-202607-001"));
    }

    @Test
    void testExecute_ValidationFailure_MissingAssetId() throws Exception {
        String invalidJson = "{}";

        mockMvc.perform(put("/api/applications/1/execute")
                        .header("Authorization", "Bearer test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("参数校验失败"));
    }
}
