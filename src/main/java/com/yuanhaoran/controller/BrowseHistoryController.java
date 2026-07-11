package com.yuanhaoran.controller;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.service.BrowseHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 用户浏览历史控制器
 */
@Slf4j
@RestController
@RequestMapping("/history")
@Tag(name = "用户浏览历史")
public class BrowseHistoryController {

    @Autowired
    private BrowseHistoryService browseHistoryService;

    /**
     * 添加浏览历史
     * @param productId 商品ID
     * @return 是否添加成功
     */
    @PostMapping("/{productId}")
    @Operation(summary = "添加浏览历史")
    public ResponseEntity<?> addBrowseHistory(@PathVariable Long productId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            boolean result = browseHistoryService.addBrowseHistory(userId, productId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("添加浏览历史失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("添加浏览历史失败: " + e.getMessage());
        }
    }

    /**
     * 删除浏览历史
     * @param historyId 浏览历史ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{historyId}")
    @Operation(summary = "删除浏览历史")
    public ResponseEntity<?> removeBrowseHistory(@PathVariable Long historyId) {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            boolean result = browseHistoryService.removeBrowseHistory(userId, historyId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("删除浏览历史失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("删除浏览历史失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户浏览历史列表
     * @return 浏览历史列表
     */
    @GetMapping
    @Operation(summary = "获取浏览历史列表")
    public ResponseEntity<?> getBrowseHistory() {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            return ResponseEntity.ok(browseHistoryService.getBrowseHistoryByUserId(userId));
        } catch (Exception e) {
            log.error("获取浏览历史失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("获取浏览历史失败: " + e.getMessage());
        }
    }

    /**
     * 清空用户浏览历史
     * @return 是否清空成功
     */
    @DeleteMapping
    @Operation(summary = "清空浏览历史")
    public ResponseEntity<?> clearBrowseHistory() {
        try {
            // 从SecurityContext中获取当前用户
            CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            Long userId = userDetails.getUserId();

            boolean result = browseHistoryService.clearBrowseHistory(userId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("清空浏览历史失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body("清空浏览历史失败: " + e.getMessage());
        }
    }

}
