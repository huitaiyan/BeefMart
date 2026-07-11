package com.yuanhaoran.controller;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.entity.CartItem;
import com.yuanhaoran.service.CartService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 购物车控制器
 */
@Slf4j
@RestController
@RequestMapping("/cart")
@Tag(name = "购物车管理")
@Validated
public class CartController {

    @Autowired
    private CartService cartService;

    /**
     * 获取当前用户的购物车商品列表，包含库存信息
     * @return 购物车商品列表，包含库存信息
     */
    @GetMapping("/list")
    @Operation(summary = "获取购物车商品列表")
    public ResponseEntity<?> getCartList() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        List<com.yuanhaoran.vo.CartItemVO> cartList = cartService.getCartListWithStock(userId);
        return ResponseEntity.ok(cartList);
    }

    /**
     * 添加商品到购物车
     * @param productId 商品ID
     * @param skuId 商品规格ID
     * @param quantity 商品数量
     * @return 添加结果
     */
    @PostMapping("/add")
    @Operation(summary = "添加商品到购物车")
    public ResponseEntity<?> addToCart(
            @RequestParam @NotNull(message = "商品ID不能为空") Long productId,
            @RequestParam(required = false) Long skuId,
            @RequestParam @Min(value = 1, message = "商品数量必须大于0") Integer quantity) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        boolean success = cartService.addToCart(userId, productId, skuId, quantity);
        return ResponseEntity.ok(success ? "添加成功" : "添加失败");
    }

    /**
     * 更新购物车商品数量
     * @param cartItemId 购物车商品ID
     * @param quantity 商品数量
     * @return 更新结果
     */
    @PutMapping("/update")
    @Operation(summary = "更新购物车商品数量")
    public ResponseEntity<?> updateCartItem(
            @RequestParam @NotNull(message = "购物车商品ID不能为空") Long cartItemId,
            @RequestParam @Min(value = 1, message = "商品数量必须大于0") Integer quantity) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        boolean success = cartService.updateCartItem(userId, cartItemId, quantity);
        return ResponseEntity.ok(success ? "更新成功" : "更新失败");
    }

    /**
     * 删除购物车商品
     * @param cartItemId 购物车商品ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{cartItemId}")
    @Operation(summary = "删除购物车商品")
    public ResponseEntity<?> deleteCartItem(@PathVariable @NotNull(message = "购物车商品ID不能为空") Long cartItemId) {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        boolean success = cartService.deleteCartItem(userId, cartItemId);
        return ResponseEntity.ok(success ? "删除成功" : "删除失败");
    }

    /**
     * 清空购物车
     * @return 清空结果
     */
    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public ResponseEntity<?> clearCart() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        boolean success = cartService.clearCart(userId);
        return ResponseEntity.ok(success ? "清空成功" : "清空失败");
    }

    /**
     * 获取购物车商品数量
     * @return 购物车商品数量
     */
    @GetMapping("/count")
    @Operation(summary = "获取购物车商品数量")
    public ResponseEntity<?> getCartCount() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        
        Integer count = cartService.getCartCount(userId);
        return ResponseEntity.ok(count);
    }

}
