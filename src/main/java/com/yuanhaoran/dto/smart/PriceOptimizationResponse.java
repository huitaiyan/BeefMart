package com.yuanhaoran.dto.smart;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 价格优化响应DTO
 */
@Data
public class PriceOptimizationResponse {
    /**
     * 优化后的价格
     */
    private BigDecimal optimizedPrice;
    
    /**
     * 推荐的销售价格范围
     */
    private Map<String, BigDecimal> priceRange;
    
    /**
     * 预计销量增长百分比
     */
    private Double expectedSalesGrowth;
    
    /**
     * 预计收入增长百分比
     */
    private Double expectedRevenueGrowth;
    
    /**
     * 优化建议
     */
    private String optimizationSuggestion;
    
    /**
     * 价格影响因素分析
     */
    private Map<String, Double> factorAnalysis;
    
    /**
     * 建议的价格调整时间
     */
    private String suggestedAdjustmentTime;
    
    /**
     * 置信度（0-1）
     */
    private Double confidence;
}