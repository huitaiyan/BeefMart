package com.yuanhaoran.dto.smart;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 促销活动响应DTO
 */
@Data
public class PromotionResponse {
    /**
     * 促销活动ID
     */
    private Long id;
    
    /**
     * 促销活动名称
     */
    private String name;
    
    /**
     * 促销活动描述
     */
    private String description;
    
    /**
     * 促销类型：1-折扣，2-满减，3-满赠，4-限时特价
     */
    private Integer type;
    
    /**
     * 适用商品ID列表
     */
    private List<Long> productIds;
    
    /**
     * 适用分类ID列表
     */
    private List<Long> categoryIds;
    
    /**
     * 折扣百分比（0-100）
     */
    private Integer discountPercentage;
    
    /**
     * 满减金额
     */
    private BigDecimal fullAmount;
    
    /**
     * 满减优惠金额
     */
    private BigDecimal reduceAmount;
    
    /**
     * 特价金额
     */
    private BigDecimal specialPrice;
    
    /**
     * 起始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 每日开始时间
     */
    private String dailyStartTime;
    
    /**
     * 每日结束时间
     */
    private String dailyEndTime;
    
    /**
     * 每人限用次数
     */
    private Integer maxUsePerUser;
    
    /**
     * 总预算
     */
    private BigDecimal totalBudget;
    
    /**
     * 已使用预算
     */
    private BigDecimal usedBudget;
    
    /**
     * 状态：0-待审核，1-生效中，2-已过期，3-已取消
     */
    private Integer status;
    
    /**
     * 状态描述
     */
    private String statusDesc;
    
    /**
     * 最小订单金额
     */
    private BigDecimal minOrderAmount;
    
    /**
     * 最大优惠金额
     */
    private BigDecimal maxDiscountAmount;
    
    /**
     * 预计销量增长
     */
    private Integer expectedSalesGrowth;
    
    /**
     * 预计收入增长
     */
    private BigDecimal expectedRevenueGrowth;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 适用商品数量
     */
    private Integer applicableProductCount;
    
    /**
     * 促销效果预测
     */
    private Map<String, Object> effectPrediction;
    
    /**
     * 建议优化点
     */
    private List<String> optimizationSuggestions;
}