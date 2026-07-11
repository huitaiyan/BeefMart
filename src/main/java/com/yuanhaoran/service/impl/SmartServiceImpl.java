package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yuanhaoran.ai.PromptLoader;
import com.yuanhaoran.ai.ProductContextBuilder;
import com.yuanhaoran.ai.impl.LLMServiceImpl;
import com.yuanhaoran.dto.smart.PriceOptimizationRequest;
import com.yuanhaoran.dto.smart.PriceOptimizationResponse;
import com.yuanhaoran.dto.smart.PromotionRequest;
import com.yuanhaoran.dto.smart.PromotionResponse;
import com.yuanhaoran.entity.BrowseHistory;
import com.yuanhaoran.entity.Coupon;
import com.yuanhaoran.entity.Order;
import com.yuanhaoran.entity.OrderItem;
import com.yuanhaoran.entity.Review;
import com.yuanhaoran.mapper.BrowseHistoryMapper;
import com.yuanhaoran.mapper.OrderItemMapper;
import com.yuanhaoran.mapper.OrderMapper;
import com.yuanhaoran.service.CouponService;
import com.yuanhaoran.service.ReviewService;
import com.yuanhaoran.service.SmartService;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.service.UserService;
import com.yuanhaoran.vo.ProductVO;
import com.yuanhaoran.vo.smart.DemandPredictionVO;
import com.yuanhaoran.vo.smart.RecommendationVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 智能服务实现类
 */
@Service
public class SmartServiceImpl implements SmartService {

    private static final Logger log = LoggerFactory.getLogger(SmartServiceImpl.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private LLMServiceImpl llmService;

    @Autowired
    private ProductContextBuilder productContextBuilder;

    @Autowired
    private PromptLoader promptLoader;

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CouponService couponService;

    @Autowired
    private ReviewService reviewService;

    /** 评价摘要缓存：productId → summary */
    private final Map<Long, String> reviewSummaryCache = new ConcurrentHashMap<>();

    /**
     * 个性化推荐 — 多策略组合
     * - 新用户/数据少 → 热门商品兜底
     * - 老用户 → 内容推荐 + 协同过滤 + 热门补充
     */
    @Override
    public List<RecommendationVO> getPersonalizedRecommendations(Long userId, Integer limit) {
        // ====== 1. 判断用户数据丰富度 ======
        Long browseCount = browseHistoryMapper.selectCount(
                new LambdaQueryWrapper<BrowseHistory>().eq(BrowseHistory::getUserId, userId));
        Long orderCount = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId));
        boolean isNewUser = (browseCount + orderCount) < 3;

        // ====== 2. 多策略收集候选商品 ======
        Set<Long> candidateIds = new LinkedHashSet<>();

        if (!isNewUser) {
            // 策略1（40%）：基于浏览历史的同部位推荐
            List<ProductVO> contentBased = productService.getRecommendedProducts(userId, limit);
            addProductIds(candidateIds, contentBased);

            // 策略2（30%）：协同过滤——买了同样商品的人还买了什么
            List<Long> purchasedIds = getPurchasedProductIds(userId);
            if (!purchasedIds.isEmpty()) {
                List<Long> coPurchased = orderItemMapper.selectCoPurchasedProducts(purchasedIds, limit);
                if (coPurchased != null) candidateIds.addAll(coPurchased);
            }
        }

        // 策略3（30%）：热门商品补充（新老用户都加）
        List<ProductVO> hotProducts = productService.getHotProducts(limit);
        addProductIds(candidateIds, hotProducts);

        // ====== 3. 加载真实商品数据 ======
        List<Long> finalIds = new ArrayList<>(candidateIds);
        if (finalIds.size() > limit) finalIds = finalIds.subList(0, limit);
        if (finalIds.isEmpty()) finalIds = Arrays.asList(1L, 2L, 3L);

        List<ProductVO> products = productService.getProductsByIds(finalIds);

        // ====== 4. 加载优惠券 ======
        List<Coupon> allCoupons = loadCoupons();

        // ====== 5. 构建 RecommendationVO ======
        List<RecommendationVO> result = new ArrayList<>();
        double baseScore = 0.95;
        for (ProductVO p : products) {
            RecommendationVO vo = new RecommendationVO();
            // 兼容前端 product.id / product.name
            vo.setId(p.getId());
            vo.setProductId(p.getId());
            vo.setName(p.getName());
            vo.setProductName(p.getName());
            vo.setImage(p.getImage());
            vo.setPrice(p.getPrice());
            vo.setRating(0D);
            vo.setScore(baseScore - result.size() * 0.05);
            vo.setStockStatus(p.getStock() != null && p.getStock() > 0 ? 1 : 2);
            vo.setStockStatusDesc(p.getStock() != null && p.getStock() > 0 ? "有货" : "缺货");
            vo.setTags(Arrays.asList(nullToEmpty(p.getPart()), nullToEmpty(p.getGrade())));
            vo.setIsPromotion(false);
            vo.setPromotionInfo("");

            // 匹配最优优惠券
            Object[] best = findBestCoupon(p, allCoupons);
            vo.setBestCoupon((String) best[0]);
            vo.setCouponPrice((BigDecimal) best[1]);

            // 推荐类型和理由
            if (isNewUser) {
                vo.setRecommendationType(0);
                vo.setRecommendationTypeDesc("热门推荐");
                vo.setReason("大家都在买的热门商品");
            } else if (result.size() < limit * 0.5) {
                vo.setRecommendationType(1);
                vo.setRecommendationTypeDesc("基于浏览历史");
                vo.setReason("根据您常浏览的" + nullToEmpty(p.getPart()) + "部位精选");
            } else {
                vo.setRecommendationType(3);
                vo.setRecommendationTypeDesc("大家都在买");
                vo.setReason("购买过类似商品的用户也买了这款");
            }
            result.add(vo);
        }

        return result;
    }

    /** 评价摘要（LLM 生成 + 内存缓存） */
    @Override
    public Map<String, Object> getReviewSummary(Long productId) {
        Map<String, Object> result = new HashMap<>();
        result.put("productId", productId);

        // 检查缓存
        String cached = reviewSummaryCache.get(productId);
        if (cached != null) {
            result.put("summary", cached);
            result.put("cached", true);
            return result;
        }

        // 查评价
        List<Review> reviews = reviewService.lambdaQuery()
                .eq(Review::getProductId, productId).list();
        if (reviews.isEmpty()) {
            result.put("summary", "");
            result.put("cached", false);
            return result;
        }

        // 构建 LLM prompt
        StringBuilder reviewText = new StringBuilder();
        for (Review r : reviews) {
            if (r.getContent() != null && !r.getContent().isEmpty()) {
                reviewText.append("- ").append(r.getContent()).append(" (评分").append(r.getRating()).append("星)\n");
            }
        }
        if (reviewText.length() == 0) {
            result.put("summary", "");
            return result;
        }

        String prompt = "以下是一家牛肉销售平台某商品的用户评价，请用一句话（30字内）总结大家的普遍看法：\n" + reviewText.toString();
        String summary = llmService.chat("你是电商评论分析助手，用简洁中文总结。", prompt);

        if (summary != null && !summary.isEmpty()) {
            reviewSummaryCache.put(productId, summary);
            result.put("summary", summary);
        } else {
            result.put("summary", "");
        }
        result.put("cached", false);
        return result;
    }

    /** 语义搜索：自然语言 → 结构化搜索 */
    @Override
    public Map<String, Object> semanticSearch(String query) {
        Map<String, Object> result = new HashMap<>();
        result.put("query", query);

        // LLM 提取关键词
        String extractPrompt = "你是商品搜索助手。从用户输入中提取牛肉商品搜索关键词，只返回关键词（用空格分隔），不要解释。如果用户表达了烹饪方式（如炖汤/火锅/煎牛排），也提取对应的牛肉部位。";
        String keywords = llmService.chat(extractPrompt, query);
        if (keywords == null || keywords.trim().isEmpty()) {
            keywords = query;
        }
        result.put("keywords", keywords.trim());

        // 搜索商品
        List<ProductVO> products = productService.searchProducts(keywords.trim());
        if (products.size() < 5) {
            Set<Long> seen = new HashSet<>();
            List<ProductVO> all = new ArrayList<>(products);
            for (ProductVO p : products) seen.add(p.getId());
            // 也搜索原始查询
            for (ProductVO p : safeList(productService.searchProducts(query))) {
                if (seen.add(p.getId())) all.add(p);
            }
            products = all;
        }
        result.put("products", products.subList(0, Math.min(products.size(), 10)));
        result.put("count", products.size());
        return result;
    }

    /** AI 生成商品描述 */
    @Override
    public Map<String, Object> generateProductDescription(Long productId) {
        Map<String, Object> result = new HashMap<>();
        ProductVO p = productService.getProductDetail(productId);
        if (p == null) { result.put("error", "商品不存在"); return result; }

        result.put("productId", productId);
        result.put("productName", p.getName());

        String prompt = String.format(
            "请为以下牛肉商品写一段吸引人的商品描述（80-120字），突出卖点：\n" +
            "商品名称：%s\n部位：%s\n等级：%s\n价格：%s元\n简介：%s",
            p.getName(), nullToEmpty(p.getPart()), nullToEmpty(p.getGrade()),
            p.getPrice(), nullToEmpty(p.getDescription())
        );
        String desc = llmService.chat("你是专业的牛肉电商文案写手，描述要突出肉质、口感和适合的烹饪方式，吸引用户购买。", prompt);
        result.put("description", desc != null ? desc : p.getDescription());
        return result;
    }

    /** 智能定价（LLM 升级版） */
    @Override
    public PriceOptimizationResponse optimizePrice(PriceOptimizationRequest request) {
        PriceOptimizationResponse resp = new PriceOptimizationResponse();

        // 获取商品信息
        ProductVO product = null;
        if (request.getProductId() != null) {
            product = productService.getProductDetail(request.getProductId());
        }
        BigDecimal basePrice = request.getBasePrice() != null ? request.getBasePrice()
                : (product != null ? product.getPrice() : BigDecimal.valueOf(100));

        // 构建 LLM prompt
        int month = LocalDate.now().getMonthValue();
        String season = month >= 3 && month <= 5 ? "春季" : month >= 6 && month <= 8 ? "夏季" : month >= 9 && month <= 11 ? "秋季" : "冬季";
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是牛肉定价专家。请分析以下信息给出定价建议：\n");
        if (product != null) {
            prompt.append("商品：").append(product.getName()).append("（").append(nullToEmpty(product.getPart())).append("/").append(nullToEmpty(product.getGrade())).append("）\n");
            prompt.append("库存：").append(product.getStock()).append("件\n");
        }
        prompt.append("当前价格：").append(basePrice).append("元\n");
        prompt.append("当前季节：").append(season).append("\n");
        if (request.getCurrentStock() != null) prompt.append("库存量：").append(request.getCurrentStock()).append("\n");
        prompt.append("请给出：1)建议价格 2)一句话理由 3)预计销量变化百分比");

        String llmResult = llmService.chat("你是专业牛肉定价顾问，回复格式：建议价格|理由|销量变化%", prompt.toString());

        // 解析 LLM 结果
        if (llmResult != null && llmResult.contains("|")) {
            try {
                String[] parts = llmResult.split("\\|");
                resp.setOptimizedPrice(new BigDecimal(parts[0].replaceAll("[^0-9.]", "")));
                resp.setOptimizationSuggestion(parts.length > 1 ? parts[1].trim() : "基于市场分析");
            } catch (Exception e) {
                resp.setOptimizedPrice(basePrice);
                resp.setOptimizationSuggestion(llmResult);
            }
        } else {
            resp.setOptimizedPrice(basePrice);
            resp.setOptimizationSuggestion(llmResult != null ? llmResult : "暂无建议");
        }
        resp.setConfidence(0.85);
        return resp;
    }

    private List<ProductVO> safeList(List<ProductVO> l) { return l == null ? Collections.emptyList() : l; }

    private List<Coupon> loadCoupons() {
        try { return couponService.getAvailableCoupons(); } catch (Exception e) { return Collections.emptyList(); }
    }

    /** 找到最优优惠券，返回 [描述, 折后价] */
    private Object[] findBestCoupon(ProductVO product, List<Coupon> coupons) {
        if (product.getPrice() == null || coupons.isEmpty()) return new Object[]{"", null};
        BigDecimal price = product.getPrice();
        BigDecimal bestPrice = price;
        String bestDesc = "";
        for (Coupon c : coupons) {
            if (c.getScopeType() != null && c.getScopeType() == 1 && !product.getId().equals(c.getProductId())) continue;
            if (c.getMinSpend() != null && price.doubleValue() < c.getMinSpend()) continue;
            BigDecimal after = price;
            if (c.getType() != null && c.getType() == 1 && c.getAmount() != null) {
                after = price.subtract(BigDecimal.valueOf(c.getAmount()));
            } else if (c.getType() != null && c.getType() == 2 && c.getDiscount() != null) {
                after = price.multiply(BigDecimal.valueOf(c.getDiscount()));
            }
            if (after.compareTo(bestPrice) < 0) {
                bestPrice = after;
                bestDesc = c.getName();
            }
        }
        if (bestPrice.compareTo(price) < 0) {
            return new Object[]{bestDesc, bestPrice.setScale(2, BigDecimal.ROUND_HALF_UP)};
        }
        return new Object[]{"", null};
    }

    /** 获取用户购买过的商品ID列表 */
    private List<Long> getPurchasedProductIds(Long userId) {
        List<Long> ids = new ArrayList<>();
        try {
            List<Order> orders = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>().eq(Order::getUserId, userId));
            for (Order order : orders) {
                List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());
                if (items != null) {
                    for (OrderItem item : items) {
                        if (!ids.contains(item.getProductId())) ids.add(item.getProductId());
                    }
                }
            }
        } catch (Exception e) { log.warn("获取用户购买记录失败: {}", e.getMessage()); }
        return ids;
    }

    private void addProductIds(Set<Long> target, List<ProductVO> products) {
        if (products == null) return;
        for (ProductVO p : products) target.add(p.getId());
    }

    private String nullToEmpty(String s) { return s == null ? "" : s; }

    /**
     * 需求预测
     * @param productId 商品ID
     * @param days 预测天* @return 预测销量
     */
    @Override
    public List<DemandPredictionVO> predictDemand(Long productId, Integer days) {
        // 模拟需求预测，实际项目中可以使用时间序列分析、机器学习等方法
        List<DemandPredictionVO> predictions = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        
        // 生成未来几天的预测销量
        for (int i = 1; i <= days; i++) {
            LocalDate date = today.plusDays(i);
            DemandPredictionVO vo = new DemandPredictionVO();
            vo.setDate(date);
            
            // 基于商品ID和日期生成不同的预测销量
            int baseSales = (int) (productId % 10) + 5;
            int dayOfWeek = date.getDayOfWeek().getValue();
            
            // 周末销量增加
            int sales = baseSales;
            if (dayOfWeek == 6 || dayOfWeek == 7) {
                sales += 3;
            }
            
            vo.setPredictedSales(sales);
            vo.setConfidence(0.8 + Math.random() * 0.2);
            
            // 影响因素分析
            Map<String, Double> factorAnalysis = new HashMap<>();
            factorAnalysis.put("季节性", 0.3);
            factorAnalysis.put("日期类型", dayOfWeek == 6 || dayOfWeek == 7 ? 0.4 : 0.2);
            factorAnalysis.put("促销活动", 0.2);
            factorAnalysis.put("历史销量", 0.3);
            vo.setFactorAnalysis(factorAnalysis);
            
            // 日期类型
            vo.setDateType(dayOfWeek == 6 || dayOfWeek == 7 ? 2 : 1);
            vo.setDateTypeDesc(dayOfWeek == 6 || dayOfWeek == 7 ? "周末" : "工作日");
            
            // 建议库存水平
            vo.setRecommendedStock(sales + 5);
            
            // 促销活动
            vo.setHasPromotion(productId % 5 == 0);
            vo.setPromotionInfo(productId % 5 == 0 ? "满100减20" : "");
            
            // 天气模拟
            vo.setTemperature(15.0 + Math.random() * 10.0);
            vo.setWeather("晴");
            
            predictions.add(vo);
        }
        
        return predictions;
    }

    /**
     * 客服机器人问答（RAG + LLM）
     * 优先调用大模型，失败时降级到关键词匹配
     * @param question 问题
     * @param context 上下文信息（可选：userId, history 等）
     * @return 回答
     */
    @Override
    public Map<String, Object> chatWithRobot(String question, Map<String, Object> context) {
        Map<String, Object> response = new HashMap<>();
        response.put("question", question);
        response.put("timestamp", System.currentTimeMillis());

        // ========== 1. 尝试 LLM 调用 ==========
        try {
            // 1a. 加载系统提示词
            String systemPrompt = promptLoader.loadCustomerServicePrompt();

            // 1b. 构建商品上下文（RAG 检索）
            String productContext = productContextBuilder.buildContext(question);

            // 1c. 拼接完整的用户消息：商品上下文 + 用户问题
            StringBuilder userMessage = new StringBuilder();
            userMessage.append(productContext);
            userMessage.append("\n\n---\n用户问题：");
            userMessage.append(question);

            // 1d. 调用大模型
            String llmAnswer = llmService.chat(systemPrompt, userMessage.toString());

            if (llmAnswer != null && !llmAnswer.isEmpty()) {
                response.put("answer", llmAnswer);
                response.put("confidence", 0.95);
                response.put("source", "llm");
                response.put("context", context);
                return response;
            }
        } catch (Exception e) {
            // LLM 调用异常，记录日志后 fallback
            log.warn("LLM 调用失败，降级到关键词匹配: {}", e.getMessage());
        }

        // ========== 2. Fallback: 关键词匹配 ==========
        String processedQuestion = question.toLowerCase()
                .replaceAll("[!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~]", "").trim();

        Map<String, String> qaMap = buildQAMap();
        String answer = matchQuestion(processedQuestion, qaMap);

        if (answer == null) {
            answer = "感谢您的咨询，我们的客服人员会尽快为您解答。您也可以拨打客服电话400-123-4567获取更多帮助。";
        }

        response.put("answer", answer);
        response.put("confidence", 0.70);
        response.put("source", "keyword");
        response.put("context", context);
        return response;
    }

    /**
     * 构建常见问题映射表
     */
    private Map<String, String> buildQAMap() {
        Map<String, String> qaMap = new LinkedHashMap<>();
        qaMap.put("如何查看我的订单", "登录系统后，点击顶部导航栏的\"我的订单\"，您可以在订单列表页面查看所有订单的状态和详情。您也可以使用订单号搜索特定订单。");
        qaMap.put("如何退换货", "如果您需要退换货，可以在订单详情页面点击\"申请退换货\"按钮，填写退换货原因和上传相关凭证，提交申请后等待客服审核。审核通过后，您可以按照系统提示寄回商品。");
        qaMap.put("牛肉商品的配送时间", "牛肉商品的配送时间一般为1-3个工作日，具体时间取决于您的收货地址。我们会优先使用冷链物流，确保牛肉的新鲜度。");
        qaMap.put("价格", "我们的牛肉价格根据部位、等级和产地有所不同，具体价格请查看商品详情页。");
        qaMap.put("发货", "我们一般在下单后24小时内发货，使用冷链运输确保牛肉新鲜。");
        qaMap.put("保质期", "冷冻牛肉的保质期为12个月，冷藏牛肉的保质期为3-5天。");
        qaMap.put("退款", "如果您收到的牛肉有质量问题，请在收到货后24小时内联系客服申请退款。");
        qaMap.put("优惠券", "您可以在'我的优惠券'页面查看和领取可用的优惠券。");
        qaMap.put("物流", "您可以在订单详情页查看物流轨迹，或者使用物流单号在快递公司官网查询。");
        qaMap.put("切割", "我们支持根据您的需求进行不同规格的切割，请在下单时备注您的具体要求。");
        qaMap.put("溯源", "我们的牛肉都有完整的溯源信息，您可以在商品详情页查看养殖环境、检疫证明等信息。");
        return qaMap;
    }

    /**
     * 关键词匹配：先精确匹配，再包含匹配
     */
    private String matchQuestion(String processedQuestion, Map<String, String> qaMap) {
        // 精确匹配
        for (Map.Entry<String, String> entry : qaMap.entrySet()) {
            String key = entry.getKey().replaceAll("[!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~]", "").trim();
            if (processedQuestion.equals(key)) {
                return entry.getValue();
            }
        }
        // 包含匹配
        for (Map.Entry<String, String> entry : qaMap.entrySet()) {
            String key = entry.getKey().replaceAll("[!\"#$%&'()*+,-./:;<=>?@\\[\\]^_`{|}~]", "").trim();
            if (processedQuestion.contains(key)) {
                return entry.getValue();
            }
        }
        return null;
    }

    /**
     * 创建促销活动
     * @param request 促销活动请求
     * @return 促销活动响应
     */
    @Override
    public PromotionResponse createPromotion(PromotionRequest request) {
        // 模拟创建促销活动，实际项目中需要保存到数据库
        PromotionResponse response = new PromotionResponse();
        
        // 设置基本信息
        response.setId(System.currentTimeMillis());
        response.setName(request.getName());
        response.setDescription(request.getDescription());
        response.setType(request.getType());
        response.setProductIds(request.getProductIds());
        response.setCategoryIds(request.getCategoryIds());
        response.setDiscountPercentage(request.getDiscountPercentage());
        response.setFullAmount(request.getFullAmount());
        response.setReduceAmount(request.getReduceAmount());
        response.setSpecialPrice(request.getSpecialPrice());
        response.setStartTime(request.getStartTime());
        response.setEndTime(request.getEndTime());
        response.setDailyStartTime(request.getDailyStartTime());
        response.setDailyEndTime(request.getDailyEndTime());
        response.setMaxUsePerUser(request.getMaxUsePerUser());
        response.setTotalBudget(request.getTotalBudget());
        response.setStatus(request.getStatus());
        response.setMinOrderAmount(request.getMinOrderAmount());
        response.setMaxDiscountAmount(request.getMaxDiscountAmount());
        
        // 设置状态描述
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(0, "待审核");
        statusMap.put(1, "生效中");
        statusMap.put(2, "已过期");
        statusMap.put(3, "已取消");
        response.setStatusDesc(statusMap.getOrDefault(request.getStatus(), "未知状态"));
        
        // 设置默认值
        response.setUsedBudget(BigDecimal.ZERO);
        response.setApplicableProductCount(request.getProductIds() != null ? request.getProductIds().size() : 0);
        response.setCreateTime(LocalDateTime.now());
        
        // 促销效果预测
        Map<String, Object> effectPrediction = new HashMap<>();
        effectPrediction.put("expectedSalesGrowth", 10.0 + Math.random() * 20.0);
        effectPrediction.put("expectedRevenueGrowth", 8.0 + Math.random() * 15.0);
        effectPrediction.put("expectedProfitGrowth", 5.0 + Math.random() * 10.0);
        effectPrediction.put("expectedCustomerGrowth", 3.0 + Math.random() * 8.0);
        response.setEffectPrediction(effectPrediction);
        
        // 建议优化点
        List<String> optimizationSuggestions = new ArrayList<>();
        optimizationSuggestions.add("建议在促销活动开始前3天进行预热");
        optimizationSuggestions.add("建议针对不同用户群体推送个性化促销信息");
        optimizationSuggestions.add("建议设置每日限量，营造稀缺感");
        response.setOptimizationSuggestions(optimizationSuggestions);
        
        return response;
    }

    /**
     * 获取商品推荐理由
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 推荐理由
     */
    @Override
    public String getRecommendationReason(Long userId, Long productId) {
        // 模拟推荐理由，实际项目中可以基于用户行为和商品特征生成
        List<String> reasons = new ArrayList<>();
        reasons.add("根据您的购买历史，您可能喜欢这款产品");
        reasons.add("这款产品近期销量很高，很受欢迎");
        reasons.add("这款产品与您之前浏览的商品相似");
        reasons.add("这款产品正在进行促销活动，性价比很高");
        reasons.add("这款产品的评价很好，用户满意度高");
        
        // 随机选择一个理由
        Random random = new Random();
        return reasons.get(random.nextInt(reasons.size()));
    }

    /**
     * 获取促销建议
     * @param productId 商品ID
     * @return 促销建议
     */
    @Override
    public Map<String, Object> getPromotionSuggestions(Long productId) {
        // 模拟促销建议，实际项目中可以基于商品销售数据、季节因素等生成
        Map<String, Object> suggestions = new HashMap<>();
        
        // 推荐的促销类型
        List<Map<String, Object>> recommendedPromotions = new ArrayList<>();
        
        // 折扣促销
        Map<String, Object> discountPromotion = new HashMap<>();
        discountPromotion.put("type", 1);
        discountPromotion.put("name", "折扣促销");
        discountPromotion.put("description", "建议设置8-9折的折扣，吸引更多用户购买");
        discountPromotion.put("expectedEffect", "预计销量增长15-25%");
        recommendedPromotions.add(discountPromotion);
        
        // 满减促销
        Map<String, Object> fullReducePromotion = new HashMap<>();
        fullReducePromotion.put("type", 2);
        fullReducePromotion.put("name", "满减促销");
        fullReducePromotion.put("description", "建议设置满100减20，满200减50的满减活动");
        fullReducePromotion.put("expectedEffect", "预计销量增长20-30%");
        recommendedPromotions.add(fullReducePromotion);
        
        // 限时特价
        Map<String, Object> specialPricePromotion = new HashMap<>();
        specialPricePromotion.put("type", 4);
        specialPricePromotion.put("name", "限时特价");
        specialPricePromotion.put("description", "建议在周末或节假日设置限时特价，吸引更多用户");
        specialPricePromotion.put("expectedEffect", "预计销量增长25-35%");
        recommendedPromotions.add(specialPricePromotion);
        
        suggestions.put("recommendedPromotions", recommendedPromotions);
        
        // 最佳促销时间
        suggestions.put("bestPromotionTime", "周末或节假日");
        
        // 预计效果
        suggestions.put("expectedOverallEffect", "预计销量增长15-35%，收入增长10-25%");
        
        // 风险提示
        suggestions.put("riskTips", "1. 注意控制促销预算，避免过度亏损；2. 注意库存管理，避免缺货；3. 注意用户体验，避免促销活动引起的系统压力");
        
        return suggestions;
    }

    /**
     * 获取热门商品
     * @param limit 数量限制
     * @return 热门商品列表
     */
    @Override
    public List<Long> getHotProducts(Integer limit) {
        // 模拟热门商品，实际项目中可以基于销量、浏览量等数据生成
        List<Long> hotProducts = Arrays.asList(1L, 3L, 5L, 7L, 9L, 2L, 4L, 6L, 8L, 10L);
        
        // 限制数量
        if (hotProducts.size() > limit) {
            return hotProducts.subList(0, limit);
        }
        
        return hotProducts;
    }

    /**
     * 获取滞销商品
     * @param days 滞销天数
     * @param limit 数量限制
     * @return 滞销商品列表
     */
    @Override
    public List<Long> getSlowMovingProducts(Integer days, Integer limit) {
        // 模拟滞销商品，实际项目中可以基于销售数据生成
        List<Long> slowMovingProducts = Arrays.asList(11L, 12L, 13L, 14L, 15L, 16L, 17L, 18L, 19L, 20L);
        
        // 限制数量
        if (slowMovingProducts.size() > limit) {
            return slowMovingProducts.subList(0, limit);
        }
        
        return slowMovingProducts;
    }

}