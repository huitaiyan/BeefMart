package com.yuanhaoran.controller;

import com.yuanhaoran.service.CategoryService;
import com.yuanhaoran.entity.Category;
import com.yuanhaoran.vo.CategoryVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 */
@Slf4j
@RestController
@RequestMapping("/category")
@Tag(name = "商品分类管理")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取分类树
     * @return 分类树
     */
    @GetMapping("/tree")
    @Operation(summary = "获取分类树")
    public ResponseEntity<?> getCategoryTree() {
        List<CategoryVO> categoryTree = categoryService.getCategoryTree();
        return ResponseEntity.ok(categoryTree);
    }

    /**
     * 获取一级分类列表
     * @return 一级分类列表
     */
    @GetMapping("/first-level")
    @Operation(summary = "获取一级分类列表")
    public ResponseEntity<?> getFirstLevelCategories() {
        List<Category> categories = categoryService.getFirstLevelCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * 根据父分类ID获取子分类列表
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    @GetMapping("/sub/{parentId}")
    @Operation(summary = "根据父分类ID获取子分类列表")
    public ResponseEntity<?> getSubCategories(@PathVariable Long parentId) {
        List<Category> categories = categoryService.getSubCategories(parentId);
        return ResponseEntity.ok(categories);
    }

    /**
     * 添加分类
     * @param category 分类信息
     * @return 添加结果
     */
    @PostMapping
    @Operation(summary = "添加分类")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addCategory(@RequestBody Category category) {
        Category result = categoryService.addCategory(category);
        return ResponseEntity.ok(result);
    }

    /**
     * 更新分类
     * @param category 分类信息
     * @return 更新结果
     */
    @PutMapping
    @Operation(summary = "更新分类")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCategory(@RequestBody Category category) {
        Category result = categoryService.updateCategory(category);
        return ResponseEntity.ok(result);
    }

    /**
     * 删除分类
     * @param id 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        boolean result = categoryService.deleteCategory(id);
        return ResponseEntity.ok(result);
    }

}