package com.yuanhaoran.vo.smart;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 个性化推荐VO
 */
@Data
public class RecommendationVO {
    /** 商品ID（兼容前端 product.id） */
    private Long id;
    private Long productId;

    /** 商品名称（兼容前端 product.name） */
    private String name;
    private String productName;

    private String image;
    private BigDecimal price;

    /** 使用最优优惠券后的价格 */
    private BigDecimal couponPrice;
    /** 最优优惠券描述（如"满100减20"） */
    private String bestCoupon;

    private Double rating;
    private Double score;
    private String reason;
    private Integer recommendationType;
    private String recommendationTypeDesc;
    private List<String> tags;
    private Boolean isPromotion;
    private String promotionInfo;
    private Integer stockStatus;
    private String stockStatusDesc;
}