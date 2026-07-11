package com.yuanhaoran.dto.smart;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 价格优化请求DTO
 */
@Data
public class PriceOptimizationRequest {
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 基础价格
     */
    private BigDecimal basePrice;
    
    /**
     * 当前库存
     */
    private Integer currentStock;
    
    /**
     * 目标销售周期（天）
     */
    private Integer targetSalesPeriod;
    
    /**
     * 竞争商品ID列表
     */
    private List<Long> competitorProductIds;
    
    /**
     * 是否考虑季节性因素
     */
    private Boolean considerSeasonality;
    
    /**
     * 是否考虑节假日因素
     */
    private Boolean considerHolidays;
    
    /**
     * 起始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 最低可接受价格
     */
    private BigDecimal minAcceptablePrice;
    
    /**
     * 最高可接受价格
     */
    private BigDecimal maxAcceptablePrice;
}