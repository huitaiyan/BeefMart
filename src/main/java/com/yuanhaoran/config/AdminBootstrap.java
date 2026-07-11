package com.yuanhaoran.config;

import com.yuanhaoran.entity.User;
import com.yuanhaoran.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Date;

/**
 * 管理员初始化（最小侵入）：
 * - 确保存在 username=admin 的管理员账号
 * - 确保 role=1（管理员）
 * - 确保密码为 admin（BCrypt），满足需求“管理员：账号密码为admin”
 *
 * 不影响普通用户逻辑；仅在启动时执行一次校验/修正。
 */
@Slf4j
@Component
@Profile("!test")
public class AdminBootstrap {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostConstruct
    public void initAdminUser() {
        try {
            User admin = userMapper.selectByUsername("admin");
            Date now = new Date();

            if (admin == null) {
                admin = new User();
                admin.setUsername("admin");
                admin.setName("管理员");
                admin.setPhone("13800138000");
                admin.setEmail("admin@example.com");
                admin.setRole(1);
                admin.setPassword(passwordEncoder.encode("admin"));
                admin.setCreateTime(now);
                admin.setUpdateTime(now);
                userMapper.insert(admin);
                log.info("已初始化管理员账号：admin/admin");
                return;
            }

            boolean changed = false;
            if (admin.getRole() == null || admin.getRole() != 1) {
                admin.setRole(1);
                changed = true;
            }
            // 如果当前密码不是 admin，则修正为 admin（满足验收要求）
            if (admin.getPassword() == null || !passwordEncoder.matches("admin", admin.getPassword())) {
                admin.setPassword(passwordEncoder.encode("admin"));
                changed = true;
            }
            if (changed) {
                admin.setUpdateTime(now);
                userMapper.updateById(admin);
                log.info("已修正管理员账号：admin/admin（role=1）");
            } else {
                log.info("管理员账号已存在且符合要求：admin/admin");
            }
        } catch (Exception e) {
            // 兜底：初始化失败不影响系统其它功能
            log.warn("管理员账号初始化失败：{}", e.getMessage());
        }
    }
}

