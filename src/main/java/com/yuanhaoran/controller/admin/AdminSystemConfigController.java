package com.yuanhaoran.controller.admin;

import com.yuanhaoran.annotation.OperationLog;
import com.yuanhaoran.config.SystemConfigKeys;
import com.yuanhaoran.service.NotificationService;
import com.yuanhaoran.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员-系统配置（首页界面、基本信息）
 */
@Slf4j
@RestController
@RequestMapping("/admin/config")
@Tag(name = "管理员-系统配置")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/basic")
    @Operation(summary = "获取基本信息配置")
    public ResponseEntity<Map<String, String>> getBasic() {
        return ResponseEntity.ok(systemConfigService.getByKeys(SystemConfigKeys.BASIC));
    }

    @PutMapping("/basic")
    @Operation(summary = "保存基本信息配置")
    @OperationLog(module = "系统配置", description = "保存基本信息配置")
    public ResponseEntity<?> putBasic(@RequestBody Map<String, String> body) {
        saveConfigByKeys(body, SystemConfigKeys.BASIC);
        return ResponseEntity.ok(true);
    }

    @GetMapping("/home")
    @Operation(summary = "获取首页界面配置")
    public ResponseEntity<Map<String, String>> getHome() {
        return ResponseEntity.ok(systemConfigService.getByKeys(SystemConfigKeys.HOME));
    }

    @PutMapping("/home")
    @Operation(summary = "保存首页界面配置")
    @OperationLog(module = "系统配置", description = "保存首页界面配置")
    public ResponseEntity<?> putHome(@RequestBody Map<String, String> body) {
        if (body != null && !body.isEmpty()) {
            saveConfigByKeys(body, SystemConfigKeys.HOME);
            sendHomeNoticeIfPresent(body.get("home_notice"));
        }
        return ResponseEntity.ok(true);
    }

    /** 按允许的键从 body 中提取并批量保存配置 */
    private void saveConfigByKeys(Map<String, String> body, String[] allowedKeys) {
        if (body == null || body.isEmpty()) return;
        Map<String, String> toSave = new HashMap<>();
        for (String k : allowedKeys) {
            if (body.containsKey(k) && body.get(k) != null) {
                toSave.put(k, body.get(k));
            }
        }
        if (!toSave.isEmpty()) {
            systemConfigService.setBatch(toSave);
        }
    }

    /** 若首页公告非空，则通过通知发送给所有用户 */
    private void sendHomeNoticeIfPresent(String homeNotice) {
        if (homeNotice == null || homeNotice.trim().isEmpty()) return;
        try {
            int c = notificationService.sendAnnouncementToAllUsers("首页公告", homeNotice.trim());
            log.info("首页公告已通过通知发送给 {} 位用户", c);
        } catch (Exception e) {
            log.warn("发送首页公告通知失败: {}", e.getMessage());
        }
    }
}
