package com.yuanhaoran.dto.admin;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 管理员更新用户信息 DTO
 */
@Data
public class AdminUserUpdateDTO {

    @NotNull
    private Long id;

    private String name;

    private String phone;

    private String email;

    /**
     * 角色：0-普通用户，1-管理员，2-商家（用于发货）
     */
    private Integer role;

    /**
     * 头像（URL，推荐 OSS）
     */
    private String avatar;
}

