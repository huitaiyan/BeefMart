package com.yuanhaoran.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 支付VO
 */
@Data
public class PaymentVO {

    private Long id;

    private Long orderId;

    private String orderNo;

    private String paymentNo;

    private BigDecimal amount;

    private Integer status;

    private String statusText;

    private String paymentMethod;

    private String paymentUrl;

}