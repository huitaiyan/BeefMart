package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单使用的优惠券记录（支持叠加）
 */
@Data
@TableName("order_coupon")
public class OrderCoupon implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long userId;

    private Long couponId;

    private String couponName;

    /**
     * 类型(1:满减,2:折扣)
     */
    private Integer type;

    /**
     * 适用范围(0全场,1指定商品)
     */
    private Integer scopeType;

    private Long productId;

    /**
     * 本券贡献优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 状态(0锁定,1已使用,2已释放)
     */
    private Integer status;

    private Date createTime;

    private Date updateTime;
}

