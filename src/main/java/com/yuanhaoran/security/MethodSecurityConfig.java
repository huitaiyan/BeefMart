package com.yuanhaoran.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;

/**
 * 启用方法级权限控制（@PreAuthorize 等）。
 *
 * Spring Boot 2.7.x 需要使用 EnableGlobalMethodSecurity。
 */
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class MethodSecurityConfig {
}

