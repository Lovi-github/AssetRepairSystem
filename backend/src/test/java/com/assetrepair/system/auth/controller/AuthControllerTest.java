package com.assetrepair.system.auth.controller;

import com.assetrepair.system.auth.dto.LoginRequest;
import com.assetrepair.system.auth.dto.LoginResponse;
import com.assetrepair.system.auth.dto.RegisterRequest;
import com.assetrepair.system.auth.dto.UserInfo;
import com.assetrepair.system.auth.service.AuthService;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.config.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    private String validToken;

    @BeforeEach
    void setUp() {
        validToken = jwtTokenProvider.generateToken(1L, "testuser", "EMPLOYEE");
    }

    @Test
    void testRegister_ValidRequest() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setRealName("张三");
        request.setRole(UserRole.EMPLOYEE);
        request.setDepartment("技术部");

        UserInfo userInfo = UserInfo.builder()
                .id(1L)
                .username("testuser")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        LoginResponse response = LoginResponse.builder()
                .token("jwt-token")
                .userInfo(userInfo)
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("jwt-token"))
                .andExpect(jsonPath("$.data.userInfo.username").value("testuser"))
                .andExpect(jsonPath("$.data.userInfo.realName").value("张三"))
                .andExpect(jsonPath("$.data.userInfo.department").value("技术部"));
    }

    @Test
    void testRegister_InvalidRequest() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("ab");
        request.setPassword("123");
        request.setRealName("");
        // role is null

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        UserInfo userInfo = UserInfo.builder()
                .id(1L)
                .username("testuser")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .build();

        LoginResponse response = LoginResponse.builder()
                .token("jwt-token")
                .userInfo(userInfo)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("jwt-token"))
                .andExpect(jsonPath("$.data.userInfo.username").value("testuser"));
    }

    @Test
    void testLogin_InvalidCredentials() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BusinessException(401, "用户名或密码错误"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("用户名或密码错误"));
    }

    @Test
    void testGetCurrentUser_Success() throws Exception {
        UserInfo userInfo = UserInfo.builder()
                .id(1L)
                .username("testuser")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .build();

        when(authService.getCurrentUser(1L)).thenReturn(userInfo);

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.realName").value("张三"));
    }

    @Test
    void testResign_Success() throws Exception {
        when(authService.resign(1L)).thenReturn(0);

        mockMvc.perform(post("/api/auth/resign")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(0));
    }
}
