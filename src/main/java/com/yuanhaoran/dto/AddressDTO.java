package com.yuanhaoran.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 地址DTO
 */
@Data
public class AddressDTO {

    private Long id;

    @NotBlank(message = "收货人不能为空")
    @Size(max = 50, message = "收货人姓名长度不能超过50")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Size(max = 20, message = "手机号长度不能超过20")
    private String phone;

    @NotBlank(message = "省份不能为空")
    @Size(max = 50, message = "省份名称长度不能超过50")
    private String province;

    @NotBlank(message = "城市不能为空")
    @Size(max = 50, message = "城市名称长度不能超过50")
    private String city;

    @NotBlank(message = "区县不能为空")
    @Size(max = 50, message = "区县名称长度不能超过50")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    @Size(max = 255, message = "详细地址长度不能超过255")
    private String detail;

    private Integer isDefault;

}