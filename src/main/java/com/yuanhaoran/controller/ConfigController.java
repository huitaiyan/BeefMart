package com.yuanhaoran.controller;

import com.yuanhaoran.config.SystemConfigKeys;
import com.yuanhaoran.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 公开配置接口：供前台（用户端）读取站点基本信息、首页配置，无需登录。
 */
@RestController
@RequestMapping("/config")
@Tag(name = "公开配置")
public class ConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping("/basic")
    @Operation(summary = "获取基本信息（公开）")
    public ResponseEntity<Map<String, String>> getBasic() {
        return ResponseEntity.ok(systemConfigService.getByKeys(SystemConfigKeys.BASIC));
    }

    @GetMapping("/home")
    @Operation(summary = "获取首页配置（公开）")
    public ResponseEntity<Map<String, String>> getHome() {
        return ResponseEntity.ok(systemConfigService.getByKeys(SystemConfigKeys.HOME));
    }
}
