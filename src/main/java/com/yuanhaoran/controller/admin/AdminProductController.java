package com.yuanhaoran.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yuanhaoran.dto.admin.AdminProductSaveDTO;
import com.yuanhaoran.entity.Product;
import com.yuanhaoran.service.ProductService;
import com.yuanhaoran.vo.ProductVO;
import com.yuanhaoran.annotation.OperationLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 管理员-牛肉信息管理（商品 CRUD）
 */
@Slf4j
@RestController
@RequestMapping("/admin/products")
@Tag(name = "管理员-商品管理")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/page")
    @Operation(summary = "分页查询商品（管理员）")
    public ResponseEntity<?> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String part,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String order
    ) {
        Page<Product> pageObj = new Page<>(page, size);
        IPage<ProductVO> result = productService.getProductPage(pageObj, categoryId, keyword, part, grade, sort, order, true);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Operation(summary = "新增商品（管理员）")
    @OperationLog(module = "商品管理", description = "新增商品")
    public ResponseEntity<?> create(@Valid @RequestBody AdminProductSaveDTO dto) {
        Product p = new Product();
        BeanUtils.copyProperties(dto, p);
        ProductVO vo = productService.saveProductWithSkus(p, dto.getSkus());
        return ResponseEntity.ok(vo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改商品（管理员）")
    @OperationLog(module = "商品管理", description = "修改商品")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody AdminProductSaveDTO dto) {
        Assert.isTrue(id != null, "id不能为空");
        Product existing = productService.getById(id);
        Assert.notNull(existing, "商品不存在");

        Product p = new Product();
        BeanUtils.copyProperties(dto, p);
        p.setId(id);
        ProductVO vo = productService.saveProductWithSkus(p, dto.getSkus());
        return ResponseEntity.ok(vo);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品（管理员）")
    @OperationLog(module = "商品管理", description = "删除商品")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return ResponseEntity.ok(productService.deleteProduct(id));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "上下架（管理员）")
    @OperationLog(module = "商品管理", description = "商品上下架")
    public ResponseEntity<?> status(@PathVariable Long id, @RequestParam Integer status) {
        return ResponseEntity.ok(productService.updateProductStatus(id, status));
    }
}

