package com.yuanhaoran.config;

import com.yuanhaoran.entity.*;
import com.yuanhaoran.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Date;

@Component
@Profile("test")
public class TestDataInitializer implements ApplicationRunner {

    @Autowired private UserMapper userMapper;
    @Autowired private AddressMapper addressMapper;
    @Autowired private UserCouponMapper userCouponMapper;
    @Autowired private BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String encodedPassword = passwordEncoder.encode("password123");
        Date now = new Date();
        LocalDateTime ldt = LocalDateTime.now();

        // ---- 用户 (仅首次) ----
        if (userMapper.selectCount(null) == 0) {
            User consumer  = insertUser("consumer", encodedPassword, "小王", "13800000001", "consumer@test.com", 0, 0, now);
            User consumer2 = insertUser("consumer2", encodedPassword, "小李", "13800000002", "consumer2@test.com", 0, 0, now);
            User admin     = insertUser("admin", encodedPassword, "管理员", "13800000100", "admin@test.com", 1, 0, now);
            User merchant  = insertUser("merchant", encodedPassword, "老张", "13800000200", "merchant@test.com", 2, 0, now);
            insertUser("cancelled_user", encodedPassword, "已注销", "13800000999", "cancelled@test.com", 0, 1, now);

            insertAddress(consumer.getId(), "小王", "13800000001", "北京市", "北京市", "朝阳区", "望京街道1号", 1, now);
            insertAddress(consumer.getId(), "小王公司", "13800000001", "北京市", "北京市", "海淀区", "中关村大街2号", 0, now);
            insertAddress(consumer2.getId(), "小李", "13800000002", "上海市", "上海市", "浦东新区", "陆家嘴金融城3号", 1, now);

            System.out.println("[TestDataInitializer] 用户初始化完成");
        }

        // ---- 用户优惠券 (每次启动都确保存在) ----
        if (userCouponMapper.selectCount(null) == 0) {
            insertUserCoupon(1L, 1L, 1L, "满200减30", 1, 30.0, null, 200.0, 0, ldt);
            insertUserCoupon(2L, 1L, 2L, "全场9折券", 2, null, 0.9, 100.0, 0, ldt);
            System.out.println("[TestDataInitializer] 用户优惠券初始化完成");
        }
    }

    private User insertUser(String uname, String pwd, String name, String phone, String email, int role, int status, Date now) {
        User u = new User();
        u.setUsername(uname); u.setPassword(pwd); u.setName(name);
        u.setPhone(phone); u.setEmail(email); u.setRole(role); u.setStatus(status);
        u.setNotificationEnabled(1); u.setCreateTime(now); u.setUpdateTime(now);
        userMapper.insert(u);
        return u;
    }

    private void insertAddress(Long uid, String name, String phone, String prov, String city, String dist, String detail, int def, Date now) {
        Address a = new Address();
        a.setUserId(uid); a.setConsignee(name); a.setPhone(phone);
        a.setProvince(prov); a.setCity(city); a.setDistrict(dist);
        a.setDetailAddress(detail); a.setIsDefault(def);
        addressMapper.insert(a);
    }

    private void insertUserCoupon(Long expectedId, Long uid, Long cid, String name, int type, Double amount, Double discount, Double minSpend, int scope, LocalDateTime ldt) {
        com.yuanhaoran.entity.UserCoupon uc = new com.yuanhaoran.entity.UserCoupon();
        uc.setId(expectedId); uc.setUserId(uid); uc.setCouponId(cid); uc.setCouponName(name);
        uc.setType(type); uc.setAmount(amount); uc.setDiscount(discount); uc.setMinSpend(minSpend);
        uc.setScopeType(scope); uc.setStartTime(ldt.minusDays(1)); uc.setEndTime(ldt.plusDays(30));
        uc.setExpireTime(ldt.plusDays(30)); uc.setStatus(0); uc.setReceiveTime(ldt);
        userCouponMapper.insert(uc);
    }
}