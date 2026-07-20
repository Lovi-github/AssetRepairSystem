package com.assetrepair.system.auth.repository;

import com.assetrepair.system.auth.entity.User;
import com.assetrepair.system.common.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByDepartment(String department);

    /** 按用户名或真实姓名模糊搜索 */
    List<User> findByUsernameContainingIgnoreCaseOrRealNameContainingIgnoreCase(
            String username, String realName);

    /** 查找所有活跃用户 */
    List<User> findByStatus(UserStatus status);
}
