package com.yuanhaoran.controller;

import com.yuanhaoran.security.user.CustomUserDetails;
import com.yuanhaoran.entity.Notification;
import com.yuanhaoran.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通知控制器
 */
@RestController
@RequestMapping("/notifications")
@Tag(name = "通知管理")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * 发送通知
     * @param notification 通知信息
     * @return 是否发送成功
     */
    @PostMapping
    @Operation(summary = "发送通知")
    @PreAuthorize("hasRole('ADMIN')")
    public boolean sendNotification(@RequestBody Notification notification) {
        return notificationService.sendNotification(notification);
    }

    /**
     * 标记通知为已读
     * @param id 通知ID
     * @return 是否标记成功
     */
    @PutMapping("/read/{id}")
    @Operation(summary = "标记通知为已读")
    public boolean markAsRead(
            @Parameter(name = "id", description = "通知ID", required = true) @PathVariable Long id) {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userDetails.getUserId();
        Notification n = notificationService.getById(id);
        if (n == null || n.getUserId() == null || !n.getUserId().equals(userId)) {
            return false;
        }
        return notificationService.markAsRead(id);
    }

    /**
     * 标记当前用户所有通知为已读
     * @return 是否标记成功
     */
    @PutMapping("/read-all")
    @Operation(summary = "标记当前用户所有通知为已读")
    public boolean markAllAsRead() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        return notificationService.markAllAsRead(userId);
    }

    /**
     * 获取当前用户的通知列表
     * @return 通知列表
     */
    @GetMapping("/user")
    @Operation(summary = "获取当前用户的通知列表")
    public List<Notification> getNotificationsByUserId() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        return notificationService.getNotificationsByUserId(userId);
    }

    /**
     * 获取当前用户的未读通知数量
     * @return 未读通知数量
     */
    @GetMapping("/unread-count")
    @Operation(summary = "获取当前用户的未读通知数量")
    public Integer getUnreadCount() {
        // 从SecurityContext中获取当前用户
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        // 从CustomUserDetails中获取用户ID
        Long userId = userDetails.getUserId();
        return notificationService.getUnreadCount(userId);
    }

    /**
     * 获取单条通知详情（用于公共详情页，仅能查看自己的）
     * @param id 通知ID
     * @return 通知详情，非本人或不存在返回 404
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "获取通知详情")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userDetails.getUserId();
        Notification n = notificationService.getById(id);
        if (n == null || !userId.equals(n.getUserId())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(n);
    }
    
    /**
     * 删除通知
     * @param id 通知ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除通知")
    public boolean deleteNotification(
            @Parameter(name = "id", description = "通知ID", required = true) @PathVariable Long id) {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userDetails.getUserId();
        return notificationService.deleteNotification(id, userId);
    }
    
    /**
     * 批量删除已读通知
     * @return 删除的通知数量
     */
    @DeleteMapping("/read")
    @Operation(summary = "批量删除已读通知")
    public Integer deleteReadNotifications() {
        CustomUserDetails userDetails = (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userDetails.getUserId();
        return notificationService.deleteReadNotifications(userId);
    }

}
