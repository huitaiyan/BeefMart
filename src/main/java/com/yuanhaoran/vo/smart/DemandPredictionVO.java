package com.yuanhaoran.vo.smart;

import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

/**
 * 需求预测VO
 */
@Data
public class DemandPredictionVO {
    /**
     * 预测日期
     */
    private LocalDate date;
    
    /**
     * 预测销量
     */
    private Integer predictedSales;
    
    /**
     * 实际销量（如果有）
     */
    private Integer actualSales;
    
    /**
     * 预测置信度（0-1）
     */
    private Double confidence;
    
    /**
     * 影响因素分析
     */
    private Map<String, Double> factorAnalysis;
    
    /**
     * 日期类型：1-工作日，2-周末，3-节假日
     */
    private Integer dateType;
    
    /**
     * 日期类型描述
     */
    private String dateTypeDesc;
    
    /**
     * 建议库存水平
     */
    private Integer recommendedStock;
    
    /**
     * 是否有促销活动
     */
    private Boolean hasPromotion;
    
    /**
     * 促销活动信息
     */
    private String promotionInfo;
    
    /**
     * 温度（摄氏度）
     */
    private Double temperature;
    
    /**
     * 天气状况
     */
    private String weather;
}