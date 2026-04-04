package com.aiblog.config;

import com.aiblog.entity.User;
import com.aiblog.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 首次启动时若无用户则创建默认管理员 admin / admin123。
 * 依赖 liquibase 确保先执行完数据库迁移再访问表。
 */
@Component
@org.springframework.context.annotation.DependsOn("liquibase")
@RequiredArgsConstructor
public class InitAdminRunner implements CommandLineRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Long count = userMapper.selectCount(null);
        if (count != null && count > 0) {
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setNickname("管理员");
        admin.setStatus(1);
        admin.setDeleted(0);
        userMapper.insert(admin);
    }
}
