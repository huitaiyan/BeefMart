package com.yuanhaoran.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.service.ReviewService;
import com.yuanhaoran.dto.ReviewCreateDTO;
import com.yuanhaoran.vo.ReviewVO;
import com.yuanhaoran.entity.Review;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/review")
@Tag(name = "评价管理")
@Validated
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    /**
     * 创建评价
     * @param reviewCreateDTO 评价创建信息
     * @return 评价信息
     */
    @PostMapping
    @Operation(summary = "创建评价")
    public ResponseEntity<?> createReview(@Validated @RequestBody ReviewCreateDTO reviewCreateDTO) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            ReviewVO reviewVO = reviewService.createReview(userId, reviewCreateDTO);
            return ResponseEntity.ok(reviewVO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("创建评价失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据商品ID获取评价列表
     * @param productId 商品ID
     * @param page 当前页码
     * @param size 每页大小
     * @return 评价列表
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "根据商品ID获取评价列表")
    public ResponseEntity<?> getReviewsByProductId(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<Review> pageObj = new Page<>(page, size);
            IPage<ReviewVO> reviewVOPage = reviewService.getReviewsByProductId(pageObj, productId);
            return ResponseEntity.ok(reviewVOPage);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("获取评价列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查是否可以评价
     * @param orderId 订单ID
     * @param orderItemId 订单项ID
     * @return 是否可以评价
     */
    @GetMapping("/can-review")
    @Operation(summary = "检查是否可以评价")
    public ResponseEntity<?> canReview(
            @RequestParam Long orderId,
            @RequestParam Long orderItemId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            boolean canReview = reviewService.canReview(userId, orderId, orderItemId);
            return ResponseEntity.ok(canReview);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("检查失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前用户的评价列表
     * @return 用户评价列表
     */
    @GetMapping("/user")
    @Operation(summary = "获取用户评价列表")
    public ResponseEntity<?> getReviewsByUser() {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            List<ReviewVO> reviews = reviewService.getReviewsByUserId(userId);
            return ResponseEntity.ok(reviews);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("获取评价失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除评价
     * @param reviewId 评价ID
     * @return 删除结果
     */
    @DeleteMapping("/{reviewId}")
    @Operation(summary = "删除评价")
    public ResponseEntity<?> deleteReview(@PathVariable Long reviewId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            // 从CustomUserDetails中获取用户ID
            Long userId = userDetails.getUserId();
            
            boolean success = reviewService.deleteReview(userId, reviewId);
            if (success) {
                return ResponseEntity.ok("评价删除成功");
            } else {
                return ResponseEntity.badRequest().body("评价删除失败");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("删除评价失败：" + e.getMessage());
        }
    }
}