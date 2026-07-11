package com.yuanhaoran.controller;

import com.yuanhaoran.annotation.RateLimit;
import com.yuanhaoran.dto.smart.PriceOptimizationRequest;
import com.yuanhaoran.dto.smart.PriceOptimizationResponse;
import com.yuanhaoran.dto.smart.PromotionRequest;
import com.yuanhaoran.dto.smart.PromotionResponse;
import com.yuanhaoran.service.SmartService;
import com.yuanhaoran.vo.smart.DemandPredictionVO;
import com.yuanhaoran.vo.smart.RecommendationVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 智能服务控制器
 */
@RestController
@RequestMapping("/smart")
@Tag(name = "智能服务")
public class SmartController {

    @Autowired
    private SmartService smartService;

    /**
     * 个性化推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐商品列表
     */
    @GetMapping("/recommendations")
    @Operation(summary = "个性化推荐")
    public List<RecommendationVO> getPersonalizedRecommendations(
            @Parameter(name = "userId", description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(name = "limit", description = "推荐数量", required = true) @RequestParam Integer limit) {
        return smartService.getPersonalizedRecommendations(userId, limit);
    }

    /**
     * 需求预测
     * @param productId 商品ID
     * @param days 预测天数
     * @return 预测销量
     */
    @GetMapping("/demand")
    @Operation(summary = "需求预测")
    public List<DemandPredictionVO> predictDemand(
            @Parameter(name = "productId", description = "商品ID", required = true) @RequestParam Long productId,
            @Parameter(name = "days", description = "预测天数", required = true) @RequestParam Integer days) {
        return smartService.predictDemand(productId, days);
    }

    /**
     * 客服机器人问答
     * @param question 问题
     * @param context 上下文信息
     * @return 回答
     */
    @PostMapping("/chat")
    @Operation(summary = "客服机器人问答")
    @RateLimit(period = 60, count = 20, message = "客服问答太频繁，请稍后再试")
    public Map<String, Object> chatWithRobot(
            @Parameter(name = "question", description = "问题", required = true) @RequestBody Map<String, Object> body) {
        String question = (String) body.get("question");
        Map<String, Object> context = (Map<String, Object>) body.get("context");
        if (context == null) {
            context = new java.util.HashMap<>();
        }
        return smartService.chatWithRobot(question, context);
    }

    /**
     * 创建促销活动
     * @param request 促销活动请求
     * @return 促销活动响应
     */
    @PostMapping("/promotion")
    @Operation(summary = "创建促销活动")
    public PromotionResponse createPromotion(
            @RequestBody PromotionRequest request) {
        return smartService.createPromotion(request);
    }

    /**
     * 获取商品推荐理由
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 推荐理由
     */
    @GetMapping("/recommendation/reason")
    @Operation(summary = "获取商品推荐理由")
    public String getRecommendationReason(
            @Parameter(name = "userId", description = "用户ID", required = true) @RequestParam Long userId,
            @Parameter(name = "productId", description = "商品ID", required = true) @RequestParam Long productId) {
        return smartService.getRecommendationReason(userId, productId);
    }

    /**
     * 获取促销建议
     * @param productId 商品ID
     * @return 促销建议
     */
    @GetMapping("/promotion/suggestions")
    @Operation(summary = "获取促销建议")
    public Map<String, Object> getPromotionSuggestions(
            @Parameter(name = "productId", description = "商品ID", required = true) @RequestParam Long productId) {
        return smartService.getPromotionSuggestions(productId);
    }

    /**
     * 获取热门商品
     * @param limit 数量限制
     * @return 热门商品列表
     */
    @GetMapping("/hot-products")
    @Operation(summary = "获取热门商品")
    public List<Long> getHotProducts(
            @Parameter(name = "limit", description = "数量限制", required = true) @RequestParam Integer limit) {
        return smartService.getHotProducts(limit);
    }

    /**
     * 获取滞销商品
     * @param days 滞销天数
     * @param limit 数量限制
     * @return 滞销商品列表
     */
    @GetMapping("/slow-moving-products")
    @Operation(summary = "获取滞销商品")
    public List<Long> getSlowMovingProducts(
            @Parameter(name = "days", description = "滞销天数", required = true) @RequestParam Integer days,
            @Parameter(name = "limit", description = "数量限制", required = true) @RequestParam Integer limit) {
        return smartService.getSlowMovingProducts(days, limit);
    }

    /**
     * 获取商品评价摘要（LLM生成，内存缓存）
     */
    @GetMapping("/review-summary/{productId}")
    @Operation(summary = "获取商品评价摘要")
    public Map<String, Object> getReviewSummary(
            @Parameter(name = "productId", description = "商品ID", required = true) @PathVariable Long productId) {
        return smartService.getReviewSummary(productId);
    }

    /**
     * 语义搜索：自然语言 → 结构化搜索
     */
    @GetMapping("/semantic-search")
    @Operation(summary = "语义搜索")
    public Map<String, Object> semanticSearch(
            @Parameter(name = "q", description = "自然语言查询", required = true) @RequestParam String q) {
        return smartService.semanticSearch(q);
    }

    /**
     * AI 生成商品描述
     */
    @GetMapping("/product-description/{productId}")
    @Operation(summary = "AI 生成商品描述")
    public Map<String, Object> generateProductDescription(
            @Parameter(name = "productId", description = "商品ID", required = true) @PathVariable Long productId) {
        return smartService.generateProductDescription(productId);
    }

    /**
     * 智能定价建议（LLM 升级版）
     */
    @PostMapping("/price")
    @Operation(summary = "智能定价建议")
    public PriceOptimizationResponse optimizePrice(@RequestBody PriceOptimizationRequest request) {
        return smartService.optimizePrice(request);
    }

}