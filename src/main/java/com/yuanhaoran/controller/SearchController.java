package com.yuanhaoran.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.service.ProductSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 商品搜索控制器
 */
@RestController
@RequestMapping("/search")
@Tag(name = "商品搜索")
public class SearchController {

    @Autowired
    private ProductSearchService productSearchService;

    @GetMapping("/product")
    @Operation(summary = "搜索商品（支持ES/降级DB）")
    public ResponseEntity<?> searchProduct(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        IPage<Product> result = productSearchService.search(keyword, page, size);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/engine/status")
    @Operation(summary = "获取搜索引擎状态")
    public ResponseEntity<?> engineStatus() {
        boolean esAvailable = productSearchService.isElasticsearchAvailable();
        return ResponseEntity.ok(java.util.Map.of(
                "engine", esAvailable ? "elasticsearch" : "database",
                "esAvailable", esAvailable
        ));
    }
}
