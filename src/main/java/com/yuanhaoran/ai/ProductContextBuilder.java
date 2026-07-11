package com.yuanhaoran.ai;

import com.yuanhaoran.entity.Coupon;
import com.yuanhaoran.entity.Review;
import com.yuanhaoran.service.CouponService;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.service.ReviewService;
import com.yuanhaoran.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class ProductContextBuilder {

    @Autowired private ProductService productService;
    @Autowired private ReviewService reviewService;
    @Autowired private CouponService couponService;
    @Autowired private LLMConfig llmConfig;
    @Autowired private PromptLoader promptLoader;

    private static final List<String> BEEF_PARTS = Arrays.asList(
            "眼肉", "西冷", "菲力", "牛腩", "牛腱", "上脑", "肥牛",
            "板腱", "牛柳", "T骨", "战斧", "牛仔骨", "牛尾", "牛舌",
            "里脊", "外脊", "黄瓜条", "米龙", "牛霖"
    );

    private static final List<String> BEEF_GRADES = Arrays.asList(
            "M1", "M2", "M3", "M4", "M5", "M6", "M7", "M8", "M9",
            "PRIME", "CHOICE", "SELECT", "A5", "A4", "A3"
    );

    private static final List<String> PRODUCT_INTENT_KEYWORDS = Arrays.asList(
            "推荐", "买", "多少钱", "价格", "售价", "单价", "哪个好", "哪种好",
            "有什么区别", "哪个部位", "选哪个", "怎么选", "怎么挑",
            "有卖", "有没有", "有吗", "在售", "有货吗", "库存",
            "牛肉", "牛排", "和牛", "安格斯", "部位", "等级", "什么肉",
            "火锅", "煎", "烤", "涮", "炖", "炒", "卤",
            "新鲜", "进口", "国产", "现货",
            "便宜", "贵的", "性价比", "划算",
            "送礼", "请客", "聚餐", "家庭", "日常",
            "特价", "打折", "促销", "优惠", "活动商品",
            "新品", "热卖", "热销", "热门", "当季",
            "对比", "比较", "区别",
            "好吃", "口感", "嫩", "香", "美味", "好吃吗",
            "怎么样", "如何", "哪种", "哪一个"
    );

    private static final Map<String, List<String>> COOKING_PARTS = new LinkedHashMap<>();
    static {
        COOKING_PARTS.put("煎", Arrays.asList("眼肉", "西冷", "菲力", "上脑"));
        COOKING_PARTS.put("烤", Arrays.asList("眼肉", "西冷", "上脑", "战斧", "T骨", "牛仔骨"));
        COOKING_PARTS.put("炖", Arrays.asList("牛腩", "牛腱", "上脑", "牛尾"));
        COOKING_PARTS.put("煮", Arrays.asList("牛腩", "牛腱", "牛尾"));
        COOKING_PARTS.put("涮", Arrays.asList("肥牛", "上脑"));
        COOKING_PARTS.put("火锅", Arrays.asList("肥牛", "上脑", "板腱"));
        COOKING_PARTS.put("炒", Arrays.asList("西冷", "牛柳", "里脊", "黄瓜条"));
        COOKING_PARTS.put("卤", Arrays.asList("牛腱", "牛舌"));
    }

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "我", "想", "要", "买", "购买", "的", "了", "吗", "呢", "吧", "啊",
            "那个", "哪个", "哪", "一", "点", "好", "一点", "一下", "这个",
            "什么", "怎么", "如何", "适合", "值得", "可以", "推荐", "帮忙",
            "做", "给", "请问", "帮忙"
    ));

    public String buildContext(String question) {
        if (!isProductRelated(question)) {
            return "（用户当前问题与商品选购无关，请根据你的知识直接回答，不要引用或推荐任何商品）";
        }
        int maxProducts = llmConfig.getMaxProducts();
        Set<Long> seenIds = new LinkedHashSet<>();
        List<ProductVO> allProducts = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : COOKING_PARTS.entrySet()) {
            if (question.contains(entry.getKey())) {
                for (String part : entry.getValue()) {
                    addUnique(allProducts, productService.getProductsByPart(part), seenIds);
                }
            }
        }
        for (String part : BEEF_PARTS) {
            if (question.contains(part)) {
                addUnique(allProducts, productService.getProductsByPart(part), seenIds);
            }
        }
        for (String grade : BEEF_GRADES) {
            if (question.toUpperCase().contains(grade.toUpperCase())) {
                addUnique(allProducts, productService.getProductsByGrade(grade), seenIds);
            }
        }
        String keyword = extractKeyword(question);
        if (!keyword.isEmpty()) {
            addUnique(allProducts, productService.searchProducts(keyword), seenIds);
        }
        if (allProducts.size() < 3) {
            for (String broad : Arrays.asList("牛肉", "牛排")) {
                if (!question.contains(broad)) {
                    addUnique(allProducts, productService.searchProducts(broad), seenIds);
                }
            }
        }
        if (allProducts.size() > maxProducts) {
            allProducts = allProducts.subList(0, maxProducts);
        }
        if (allProducts.isEmpty()) {
            return "（数据库未搜索到与用户问题匹配的商品，请如实告知用户，不要编造商品）";
        }
        return formatProducts(allProducts);
    }

    private String formatProducts(List<ProductVO> products) {
        Map<Long, double[]> ratingMap = buildRatingMap(products);
        List<Coupon> coupons = loadAvailableCoupons();
        StringBuilder sb = new StringBuilder();
        sb.append("| 序号 | 商品名称 | 价格 | 部位 | 等级 | 库存 | 评分 | 可用优惠券 |\n");
        sb.append("|------|----------|------|------|------|------|------|------------|\n");
        int index = 1;
        for (ProductVO p : products) {
            double[] rd = ratingMap.getOrDefault(p.getId(), new double[]{0, 0});
            String couponInfo = matchCoupons(p, coupons);
            sb.append("| ").append(index++).append(" | ");
            sb.append(nullToEmpty(p.getName())).append(" | ");
            sb.append("¥").append(p.getPrice() != null ? p.getPrice().toString() : "-").append(" | ");
            sb.append(nullToEmpty(p.getPart())).append(" | ");
            sb.append(nullToEmpty(p.getGrade())).append(" | ");
            sb.append(p.getStock() != null ? p.getStock() : "-").append(" | ");
            if (rd[1] > 0) {
                sb.append(String.format("%.1f分(%d条)", rd[0], (int) rd[1]));
            } else {
                sb.append("-");
            }
            sb.append(" | ");
            sb.append(couponInfo.isEmpty() ? "-" : couponInfo);
            sb.append(" |\n");
        }
        String template = promptLoader.loadProductContextTemplate();
        if (template != null && !template.isEmpty()) {
            return template.replace("{product_list}", sb.toString());
        }
        return "以下是平台商品信息：\n\n" + sb.toString();
    }

    private Map<Long, double[]> buildRatingMap(List<ProductVO> products) {
        Map<Long, double[]> map = new LinkedHashMap<>();
        try {
            List<Long> ids = products.stream().map(ProductVO::getId).collect(Collectors.toList());
            List<Review> reviews = reviewService.lambdaQuery().in(Review::getProductId, ids).list();
            Map<Long, List<Review>> grouped = reviews.stream().collect(Collectors.groupingBy(Review::getProductId));
            for (Long pid : ids) {
                List<Review> list = grouped.get(pid);
                if (list != null && !list.isEmpty()) {
                    double avg = list.stream().mapToInt(Review::getRating).average().orElse(0);
                    map.put(pid, new double[]{avg, list.size()});
                }
            }
        } catch (Exception e) { }
        return map;
    }

    private List<Coupon> loadAvailableCoupons() {
        try { return couponService.getAvailableCoupons(); } catch (Exception e) { return Collections.emptyList(); }
    }

    private String matchCoupons(ProductVO product, List<Coupon> coupons) {
        if (coupons.isEmpty() || product.getPrice() == null) return "";
        BigDecimal price = product.getPrice();
        List<String> matched = new ArrayList<>();
        for (Coupon c : coupons) {
            if (c.getScopeType() != null && c.getScopeType() == 1 && !product.getId().equals(c.getProductId())) continue;
            if (c.getMinSpend() != null && price.doubleValue() < c.getMinSpend()) continue;
            if (c.getType() != null && c.getType() == 1 && c.getAmount() != null) {
                matched.add("满" + fmtAmt(c.getMinSpend()) + "减" + fmtAmt(c.getAmount()));
            }
            if (c.getType() != null && c.getType() == 2 && c.getDiscount() != null) {
                matched.add(fmtDisc(c.getDiscount()) + "折");
            }
            if (matched.size() >= 2) break;
        }
        return String.join(",", matched);
    }

    private String fmtAmt(Double v) { if (v == null) return "0"; long n = v.longValue(); return n == v.doubleValue() ? String.valueOf(n) : v.toString(); }
    private String fmtDisc(Double d) { if (d == null) return ""; double v = d * 10; return v == Math.floor(v) ? String.valueOf((int) v) : String.format("%.1f", v); }

    private String extractKeyword(String question) {
        String[] words = question.split("[，。！？、；：\\\\s]+");
        List<String> meaningful = new ArrayList<>();
        for (String w : words) {
            String t = w.trim();
            if (t.isEmpty() || t.length() > 10) continue;
            if (STOP_WORDS.contains(t)) continue;
            meaningful.add(t);
        }
        if (meaningful.size() > 3) meaningful = meaningful.subList(0, 3);
        return String.join(" ", meaningful);
    }

    private boolean isProductRelated(String question) {
        if (question == null || question.trim().isEmpty()) return false;
        for (String kw : PRODUCT_INTENT_KEYWORDS) { if (question.contains(kw)) return true; }
        for (String p : BEEF_PARTS) { if (question.contains(p)) return true; }
        for (String g : BEEF_GRADES) { if (question.toUpperCase().contains(g.toUpperCase())) return true; }
        for (String c : COOKING_PARTS.keySet()) { if (question.contains(c)) return true; }
        return false;
    }

    private void addUnique(List<ProductVO> target, List<ProductVO> source, Set<Long> seenIds) {
        if (source == null) return;
        for (ProductVO p : source) { if (seenIds.add(p.getId())) target.add(p); }
    }

    private String nullToEmpty(String s) { return s == null ? "-" : s; }
}
