package com.yuanhaoran.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 发货请求 DTO：物流公司、运单号、快递站、发货人信息
 */
@Data
public class ShipOrderDTO {

    @NotBlank(message = "物流公司不能为空")
    private String logisticsCompany;

    /** 运单号：选填，为空时按当前时间自动生成 */
    private String logisticsNo;

    /** 快递站/网点（选填） */
    private String expressStation;

    /** 发货人姓名（选填） */
    private String shipperName;

    /** 发货人电话（选填） */
    private String shipperPhone;

    /** 发货人地址（选填） */
    private String shipperAddress;
}
