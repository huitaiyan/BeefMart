package com.yuanhaoran.dto.admin;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 管理员重置用户密码 DTO
 */
@Data
public class AdminResetPasswordDTO {

    @NotNull
    private Long userId;

    @NotBlank
    private String newPassword;

    @NotBlank
    private String phone;

    @NotBlank
    private String verificationCode;

    @NotBlank
    private String adminPassword;
}

