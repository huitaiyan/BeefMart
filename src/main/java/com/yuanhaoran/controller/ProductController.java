package com.yuanhaoran.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.vo.ProductVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 商品控制器
 */
@Slf4j
@RestController
@RequestMapping("/product")
@Tag(name = "商品管理")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 获取商品详情
     * @param id 商品ID
     * @return 商品详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取商品详情")
    public ResponseEntity<?> getProductDetail(@PathVariable Long id) {
        ProductVO productVO = productService.getProductDetail(id);
        return ResponseEntity.ok(productVO);
    }

    /**
     * 分页查询商品
     * @param page 当前页码
     * @param size 每页大小
     * @param categoryId 分类ID
     * @param keyword 关键词
     * @param part 牛肉部位
     * @param grade 等级
     * @return 分页结果
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询商品")
    public ResponseEntity<?> getProductPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String part,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String order) {
        Page<Product> pageObj = new Page<>(page, size);
        return ResponseEntity.ok(productService.getProductPage(pageObj, categoryId, keyword, part, grade, sort, order, false));
    }

    /**
     * 根据分类ID查询商品
     * @param categoryId 分类ID
     * @return 商品列表
     */
    @GetMapping("/category/{categoryId}")
    @Operation(summary = "根据分类ID查询商品")
    public ResponseEntity<?> getProductsByCategoryId(@PathVariable Long categoryId) {
        return ResponseEntity.ok(productService.getProductsByCategoryId(categoryId));
    }

    /**
     * 根据关键词搜索商品
     * @param keyword 关键词
     * @return 商品列表
     */
    @GetMapping("/search")
    @Operation(summary = "根据关键词搜索商品")
    public ResponseEntity<?> searchProducts(@RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }

    /**
     * 根据牛肉部位查询商品
     * @param part 牛肉部位
     * @return 商品列表
     */
    @GetMapping("/part/{part}")
    @Operation(summary = "根据牛肉部位查询商品")
    public ResponseEntity<?> getProductsByPart(@PathVariable String part) {
        return ResponseEntity.ok(productService.getProductsByPart(part));
    }

    /**
     * 根据等级查询商品
     * @param grade 等级
     * @return 商品列表
     */
    @GetMapping("/grade/{grade}")
    @Operation(summary = "根据等级查询商品")
    public ResponseEntity<?> getProductsByGrade(@PathVariable String grade) {
        return ResponseEntity.ok(productService.getProductsByGrade(grade));
    }

    /**
     * 添加商品
     * @param product 商品信息
     * @return 添加结果
     */
    @PostMapping
    @Operation(summary = "添加商品")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addProduct(@RequestBody Product product) {
        return ResponseEntity.ok(productService.addProduct(product));
    }

    /**
     * 更新商品
     * @param product 商品信息
     * @return 更新结果
     */
    @PutMapping
    @Operation(summary = "更新商品")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProduct(@RequestBody Product product) {
        return ResponseEntity.ok(productService.updateProduct(product));
    }

    /**
     * 删除商品
     * @param id 商品ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.deleteProduct(id));
    }

    /**
     * 上下架商品
     * @param id 商品ID
     * @param status 状态：0-下架，1-上架
     * @return 操作结果
     */
    @PutMapping("/status/{id}")
    @Operation(summary = "上下架商品")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        return ResponseEntity.ok(productService.updateProductStatus(id, status));
    }

    /**
     * 测试接口
     * @return 测试字符串
     */
    @GetMapping("/test")
    @Operation(summary = "测试接口")
    public ResponseEntity<?> test() {
        return ResponseEntity.ok("Hello, Product!");
    }

    /**
     * 获取热门商品
     * @param limit 数量限制
     * @return 热门商品列表
     */
    @GetMapping("/hot")
    @Operation(summary = "获取热门商品")
    public ResponseEntity<?> getHotProducts(
            @RequestParam(defaultValue = "5") Integer limit) {
        return ResponseEntity.ok(productService.getHotProducts(limit));
    }

    /**
     * 获取推荐商品
     * @param userId 用户ID
     * @param limit 数量限制
     * @return 推荐商品列表
     */
    @GetMapping("/recommended")
    @Operation(summary = "获取推荐商品")
    public ResponseEntity<?> getRecommendedProducts(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "5") Integer limit) {
        return ResponseEntity.ok(productService.getRecommendedProducts(userId, limit));
    }

    /**
     * 根据ID列表按顺序获取商品（用于首页推荐，仅返回上架商品）
     * @param ids 商品ID，逗号分隔，如 1,2,3
     * @return 商品列表
     */
    @GetMapping("/by-ids")
    @Operation(summary = "根据ID列表获取商品（首页推荐）")
    public ResponseEntity<?> getProductsByIds(@RequestParam String ids) {
        if (ids == null || ids.trim().isEmpty()) {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
        List<Long> idList = Arrays.stream(ids.split("[,，\\s]+"))
                .map(String::trim).filter(s -> !s.isEmpty())
                .map(s -> { try { return Long.parseLong(s); } catch (NumberFormatException e) { return null; } })
                .filter(id -> id != null && id > 0)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(productService.getProductsByIds(idList));
    }

}