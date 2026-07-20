package com.assetrepair.system.auth.service;

import com.assetrepair.system.auth.dto.*;
import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.auth.repository.UserRepository;
import com.assetrepair.system.common.BusinessException;
import com.assetrepair.system.common.enums.UserRole;
import com.assetrepair.system.common.enums.UserStatus;
import com.assetrepair.system.config.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        // 校验用户名唯一
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }

        // 角色只能为 EMPLOYEE 或 DEPT_LEADER（IT_ADMIN 需由已有管理员创建）
        if (request.getRole() == UserRole.IT_ADMIN) {
            throw new BusinessException(400, "不能注册为IT管理员");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .realName(request.getRealName())
                .role(request.getRole())
                .department(request.getDepartment())
                .email(request.getEmail())
                .phone(request.getPhone())
                .status(UserStatus.ACTIVE)
                .build();

        user = userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole().name());

        return LoginResponse.builder()
                .token(token)
                .userInfo(UserInfo.fromEntity(user))
                .build();
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (user.getStatus() == UserStatus.RESIGNED) {
            throw new BusinessException(403, "账号已注销，无法登录");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole().name());

        return LoginResponse.builder()
                .token(token)
                .userInfo(UserInfo.fromEntity(user))
                .build();
    }

    public UserInfo getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        return UserInfo.fromEntity(user);
    }

    @Transactional
    public int resign(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));

        if (user.getStatus() == UserStatus.RESIGNED) {
            throw new BusinessException(400, "用户已离职");
        }

        user.setStatus(UserStatus.RESIGNED);
        userRepository.save(user);

        // 注意：将用户名下 ASSIGNED 资产标记为 PENDING_RECLAIM 的逻辑需要 AssetRepository
        // 此处返回 0，等 Asset 模块实现后再通过 AOP 或直接调用来完善
        return 0;
    }

    /** 按关键字模糊搜索用户（用户名或真实姓名） */
    public List<UserInfo> searchUsers(String keyword) {
        List<User> users;
        if (keyword == null || keyword.isBlank()) {
            users = userRepository.findByStatus(UserStatus.ACTIVE);
        } else {
            String pattern = keyword.trim();
            users = userRepository
                    .findByUsernameContainingIgnoreCaseOrRealNameContainingIgnoreCase(pattern, pattern);
        }
        return users.stream().map(UserInfo::fromEntity).toList();
    }

    /** 获取所有活跃用户 */
    public List<UserInfo> getActiveUsers() {
        List<User> users = userRepository.findByStatus(UserStatus.ACTIVE);
        return users.stream().map(UserInfo::fromEntity).toList();
    }
}
