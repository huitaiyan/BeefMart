package com.yuanhaoran.config;

import org.springframework.security.test.context.support.WithSecurityContext;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * 测试用：在 SecurityContext 中注入 CustomUserDetails（普通用户或管理员）
 */
@Retention(RetentionPolicy.RUNTIME)
@WithSecurityContext(factory = WithCustomUserSecurityContextFactory.class)
public @interface WithCustomUser {

    long userId() default 1L;

    String username() default "testuser";

    String[] roles() default "USER";
}
