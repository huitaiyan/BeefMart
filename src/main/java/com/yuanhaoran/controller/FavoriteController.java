package com.yuanhaoran.controller;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 用户收藏控制器
 */
@Slf4j
@RestController
@RequestMapping("/favorites")
@Tag(name = "用户收藏")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    /**
     * 添加收藏
     * @param productId 商品ID
     * @return 是否添加成功
     */
    @PostMapping("/{productId}")
    @Operation(summary = "添加收藏")
    public ResponseEntity<?> addFavorite(@PathVariable Long productId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            boolean result = favoriteService.addFavorite(userId, productId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("添加收藏失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("添加收藏失败: " + e.getMessage());
        }
    }

    /**
     * 删除收藏
     * @param productId 商品ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{productId}")
    @Operation(summary = "删除收藏")
    public ResponseEntity<?> removeFavorite(@PathVariable Long productId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            boolean result = favoriteService.removeFavorite(userId, productId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("删除收藏失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("删除收藏失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户收藏列表
     * @return 收藏列表
     */
    @GetMapping
    @Operation(summary = "获取收藏列表")
    public ResponseEntity<?> getFavorites() {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            return ResponseEntity.ok(favoriteService.getFavoritesByUserId(userId));
        } catch (Exception e) {
            log.error("获取收藏列表失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("获取收藏列表失败: " + e.getMessage());
        }
    }

    /**
     * 清空用户收藏
     * @return 是否清空成功
     */
    @DeleteMapping
    @Operation(summary = "清空收藏")
    public ResponseEntity<?> clearFavorites() {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            boolean result = favoriteService.clearFavorites(userId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("清空收藏失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("清空收藏失败: " + e.getMessage());
        }
    }

    /**
     * 检查商品是否已收藏
     * @param productId 商品ID
     * @return 是否已收藏
     */
    @GetMapping("/check/{productId}")
    @Operation(summary = "检查商品是否已收藏")
    public ResponseEntity<?> checkFavorite(@PathVariable Long productId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            boolean result = favoriteService.isFavorited(userId, productId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("检查收藏状态失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("检查收藏状态失败: " + e.getMessage());
        }
    }

}
