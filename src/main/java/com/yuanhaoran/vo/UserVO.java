package com.yuanhaoran.vo;

import lombok.Data;

import java.util.Date;

@Data
public class UserVO {

    private Long id;

    private String username;

    private String name;

    private String phone;

    private String email;

    private Integer role;

    /** 角色名称：普通用户/管理员/商家 */
    private String roleName;

    private String avatar;

    private Integer notificationEnabled;

    /** 状态：0 正常，1 已注销 */
    private Integer status;

    private Date createTime;

}