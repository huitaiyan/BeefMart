package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户优惠券实体类
 */
@Data
@TableName("user_coupon")
public class UserCoupon {

    /**
     * 记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 优惠券ID
     */
    private Long couponId;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 优惠券类型（1：满减券，2：折扣券）
     */
    private Integer type;

    /**
     * 优惠金额（满减券）
     */
    private Double amount;

    /**
     * 折扣比例（折扣券，如8.5折）
     */
    private Double discount;

    /**
     * 最低消费金额
     */
    private Double minSpend;

    /**
     * 有效期开始时间
     */
    private LocalDateTime startTime;

    /**
     * 有效期结束时间
     */
    private LocalDateTime endTime;

    /**
     * 用户券过期时间（领取后有效期控制）
     */
    private LocalDateTime expireTime;

    /**
     * 适用范围（0：全场，1：指定商品）
     */
    private Integer scopeType;

    /**
     * 指定商品ID（scopeType=1时生效）
     */
    private Long productId;

    /**
     * 状态（0：未使用，1：已使用，2：已过期）
     */
    private Integer status;

    /**
     * 领取时间
     */
    private LocalDateTime receiveTime;

    /**
     * 使用时间
     */
    private LocalDateTime useTime;

    /**
     * 使用的订单ID
     */
    private Long orderId;

}
