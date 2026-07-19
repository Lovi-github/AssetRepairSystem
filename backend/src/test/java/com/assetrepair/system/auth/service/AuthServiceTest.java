package com.assetrepair.system.auth.service;

import com.assetrepair.system.auth.dto.LoginRequest;
import com.assetrepair.system.auth.dto.LoginResponse;
import com.assetrepair.system.auth.dto.RegisterRequest;
import com.assetrepair.system.auth.dto.UserInfo;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.config.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    @Test
    void testRegister_Success() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setRealName("张三");
        request.setRole(UserRole.EMPLOYEE);
        request.setDepartment("技术部");

        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(jwtTokenProvider.generateToken(anyLong(), anyString(), anyString())).thenReturn("jwt-token");

        User savedUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        LoginResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertNotNull(response.getUserInfo());
        assertEquals("testuser", response.getUserInfo().getUsername());
        assertEquals("张三", response.getUserInfo().getRealName());
        assertEquals(UserRole.EMPLOYEE, response.getUserInfo().getRole());
        assertEquals("技术部", response.getUserInfo().getDepartment());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();
        assertEquals("testuser", capturedUser.getUsername());
        assertEquals("encodedPassword", capturedUser.getPassword());
        assertEquals("张三", capturedUser.getRealName());
        assertEquals(UserRole.EMPLOYEE, capturedUser.getRole());
        assertEquals(UserStatus.ACTIVE, capturedUser.getStatus());
    }

    @Test
    void testRegister_DuplicateUsername() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("existinguser");
        request.setPassword("password123");
        request.setRealName("李四");
        request.setRole(UserRole.EMPLOYEE);

        when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.register(request);
        });
        assertEquals(400, exception.getCode());
        assertEquals("用户名已存在", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegister_ITAdminRole() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setUsername("adminuser");
        request.setPassword("password123");
        request.setRealName("管理员");
        request.setRole(UserRole.IT_ADMIN);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.register(request);
        });
        assertEquals(400, exception.getCode());
        assertEquals("不能注册为IT管理员", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testLogin_Success() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateToken(1L, "testuser", "EMPLOYEE")).thenReturn("jwt-token");

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertNotNull(response.getUserInfo());
        assertEquals("testuser", response.getUserInfo().getUsername());
        assertEquals("张三", response.getUserInfo().getRealName());
        assertEquals(UserRole.EMPLOYEE, response.getUserInfo().getRole());
    }

    @Test
    void testLogin_WrongPassword() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(request);
        });
        assertEquals(401, exception.getCode());
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    void testLogin_ResignedUser() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setUsername("resigneduser");
        request.setPassword("password123");

        User user = User.builder()
                .id(1L)
                .username("resigneduser")
                .password("encodedPassword")
                .realName("已离职")
                .role(UserRole.EMPLOYEE)
                .status(UserStatus.RESIGNED)
                .build();

        when(userRepository.findByUsername("resigneduser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(request);
        });
        assertEquals(403, exception.getCode());
        assertEquals("账号已注销，无法登录", exception.getMessage());
    }

    @Test
    void testGetCurrentUser_Success() {
        // Arrange
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .department("技术部")
                .email("test@example.com")
                .phone("13800138000")
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        UserInfo userInfo = authService.getCurrentUser(1L);

        // Assert
        assertNotNull(userInfo);
        assertEquals(1L, userInfo.getId());
        assertEquals("testuser", userInfo.getUsername());
        assertEquals("张三", userInfo.getRealName());
        assertEquals(UserRole.EMPLOYEE, userInfo.getRole());
        assertEquals("技术部", userInfo.getDepartment());
        assertEquals("test@example.com", userInfo.getEmail());
        assertEquals("13800138000", userInfo.getPhone());
        assertEquals(UserStatus.ACTIVE, userInfo.getStatus());
    }

    @Test
    void testGetCurrentUser_NotFound() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.getCurrentUser(999L);
        });
        assertEquals(404, exception.getCode());
        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void testResign_Success() {
        // Arrange
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .realName("张三")
                .role(UserRole.EMPLOYEE)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        int result = authService.resign(1L);

        // Assert
        assertEquals(0, result);
        assertEquals(UserStatus.RESIGNED, user.getStatus());
        verify(userRepository).save(user);
    }

    @Test
    void testResign_AlreadyResigned() {
        // Arrange
        User user = User.builder()
                .id(1L)
                .username("resigneduser")
                .password("encodedPassword")
                .realName("已离职")
                .role(UserRole.EMPLOYEE)
                .status(UserStatus.RESIGNED)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.resign(1L);
        });
        assertEquals(400, exception.getCode());
        assertEquals("用户已离职", exception.getMessage());
    }

    @Test
    void testResign_UserNotFound() {
        // Arrange
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.resign(999L);
        });
        assertEquals(404, exception.getCode());
        assertEquals("用户不存在", exception.getMessage());
    }
}
