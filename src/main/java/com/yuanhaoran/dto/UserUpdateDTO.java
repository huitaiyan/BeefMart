package com.yuanhaoran.dto;

import lombok.Data;

import javax.validation.constraints.Size;

@Data
public class UserUpdateDTO {

    @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
    private String username;

    @Size(max = 50, message = "姓名长度不能超过50")
    private String name;

    @Size(max = 20, message = "手机号长度不能超过20")
    private String phone;

    @Size(max = 100, message = "邮箱长度不能超过100")
    private String email;

    @Size(max = 255, message = "头像URL长度不能超过255")
    private String avatar;

    private Integer notificationEnabled;

}