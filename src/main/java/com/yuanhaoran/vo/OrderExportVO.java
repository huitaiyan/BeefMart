package com.yuanhaoran.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单导出VO
 */
@Data
public class OrderExportVO {

    /** 订单号 */
    private String orderNo;

    /** 用户名 */
    private String username;

    /** 商品总价 */
    private BigDecimal totalAmount;

    /** 实付金额 */
    private BigDecimal actualAmount;

    /** 订单状态 */
    private String statusText;

    /** 支付方式 */
    private String paymentMethod;

    /** 支付时间 */
    private Date paymentTime;

    /** 收货人 */
    private String consignee;

    /** 收货人电话 */
    private String consigneePhone;

    /** 收货地址 */
    private String consigneeAddress;

    /** 物流公司 */
    private String logisticsCompany;

    /** 物流单号 */
    private String logisticsNo;

    /** 商品名称（多个用逗号分隔） */
    private String productNames;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private Date createTime;
}
