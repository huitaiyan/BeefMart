package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 优惠券实体类
 */
@Data
@TableName("coupon")
public class Coupon {

    /**
     * 优惠券ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 优惠券名称
     */
    private String name;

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
     * 发行量
     */
    private Integer totalCount;

    /**
     * 已领取数量
     */
    private Integer receivedCount;

    /**
     * 有效期开始时间
     */
    private LocalDateTime startTime;

    /**
     * 有效期结束时间
     */
    private LocalDateTime endTime;

    /**
     * 领取后有效天数（最大时长）。为空表示截至endTime
     */
    private Integer validDays;

    /**
     * 适用范围（0：全场，1：指定商品）
     */
    private Integer scopeType;

    /**
     * 指定商品ID（scopeType=1时生效）
     */
    private Long productId;

    /**
     * 状态（0：未开始，1：进行中，2：已结束）
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
