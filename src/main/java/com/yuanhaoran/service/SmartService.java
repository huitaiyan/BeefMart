package com.yuanhaoran.service;

import com.yuanhaoran.dto.smart.PriceOptimizationRequest;
import com.yuanhaoran.dto.smart.PriceOptimizationResponse;
import com.yuanhaoran.dto.smart.PromotionRequest;
import com.yuanhaoran.dto.smart.PromotionResponse;
import com.yuanhaoran.vo.smart.DemandPredictionVO;
import com.yuanhaoran.vo.smart.RecommendationVO;

import java.util.List;
import java.util.Map;

/**
 * 智能服务接口
 */
public interface SmartService {

    /**
     * 个性化推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐商品列表
     */
    List<RecommendationVO> getPersonalizedRecommendations(Long userId, Integer limit);

    /**
     * 需求预测
     * @param productId 商品ID
     * @param days 预测天数
     * @return 预测销量
     */
    List<DemandPredictionVO> predictDemand(Long productId, Integer days);

    /**
     * 价格优化
     * @param request 价格优化请求
     * @return 优化后的价格
     */
    PriceOptimizationResponse optimizePrice(PriceOptimizationRequest request);

    /**
     * 客服机器人问答
     * @param question 问题
     * @param context 上下文信息
     * @return 回答
     */
    Map<String, Object> chatWithRobot(String question, Map<String, Object> context);

    /**
     * 创建促销活动
     * @param request 促销活动请求
     * @return 促销活动响应
     */
    PromotionResponse createPromotion(PromotionRequest request);

    /**
     * 获取商品推荐理由
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 推荐理由
     */
    String getRecommendationReason(Long userId, Long productId);

    /**
     * 获取促销建议
     * @param productId 商品ID
     * @return 促销建议
     */
    Map<String, Object> getPromotionSuggestions(Long productId);

    /**
     * 获取热门商品
     * @param limit 数量限制
     * @return 热门商品列表
     */
    List<Long> getHotProducts(Integer limit);

    /**
     * 获取滞销商品
     */
    List<Long> getSlowMovingProducts(Integer days, Integer limit);

    /**
     * 获取商品评价摘要（LLM 生成，内存缓存）
     */
    Map<String, Object> getReviewSummary(Long productId);

    /**
     * 语义搜索：自然语言 → 结构化搜索条件
     * @param query 用户自然语言查询，如"天冷了想喝汤"
     * @return 包含 keywords 和 products 的搜索结果
     */
    Map<String, Object> semanticSearch(String query);

    /**
     * AI 生成商品描述（基于商品基础信息）
     * @param productId 商品ID
     * @return 生成的描述文本
     */
    Map<String, Object> generateProductDescription(Long productId);

}