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
 * 商家账号初始化：
 * - 确保存在 username=merchant 的商家账号
 * - 确保 role=2（商家）
 * - 确保密码为 123456（BCrypt），满足需求「商家：账号 merchant / 密码 123456」
 *
 * 不影响普通用户逻辑；仅在启动时执行一次校验/修正。
 */
@Slf4j
@Component
@Profile("!test")
public class MerchantBootstrap {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @PostConstruct
    public void initMerchantUser() {
        try {
            User merchant = userMapper.selectByUsername("merchant");
            Date now = new Date();

            if (merchant == null) {
                merchant = new User();
                merchant.setUsername("merchant");
                merchant.setName("商家发货员");
                merchant.setPhone("13900139000");
                merchant.setEmail("merchant@example.com");
                merchant.setRole(2);
                merchant.setPassword(passwordEncoder.encode("123456"));
                merchant.setCreateTime(now);
                merchant.setUpdateTime(now);
                userMapper.insert(merchant);
                log.info("已初始化商家账号：merchant/123456");
                return;
            }

            boolean changed = false;
            if (merchant.getRole() == null || merchant.getRole() != 2) {
                merchant.setRole(2);
                changed = true;
            }
            // 若当前密码不是 123456，则修正为 123456
            if (merchant.getPassword() == null || !passwordEncoder.matches("123456", merchant.getPassword())) {
                merchant.setPassword(passwordEncoder.encode("123456"));
                changed = true;
            }
            if (changed) {
                merchant.setUpdateTime(now);
                userMapper.updateById(merchant);
                log.info("已修正商家账号：merchant/123456（role=2）");
            } else {
                log.info("商家账号已存在且符合要求：merchant/123456");
            }
        } catch (Exception e) {
            log.warn("商家账号初始化失败：{}", e.getMessage());
        }
    }
}
