package com.yuanhaoran.security.user;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/**
 * 自定义UserDetails实现，扩展了标准User类，添加了userId属性
 */
public class CustomUserDetails extends User {

    private final Long userId;

    /**
     * 构造方法
     * @param userId 用户ID
     * @param username 用户名
     * @param password 密码
     * @param authorities 权限
     */
    public CustomUserDetails(Long userId, String username, String password, Collection authorities) {
        super(username, password, authorities);
        this.userId = userId;
    }

    /**
     * 获取用户ID
     * @return 用户ID
     */
    public Long getUserId() {
        return userId;
    }

}
