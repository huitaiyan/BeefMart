package com.yuanhaoran.annotation;

import java.lang.annotation.*;

/**
 * 限流注解
 * 基于令牌桶算法，限制方法在指定时间窗口内的调用次数
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /** 时间窗口（秒） */
    int period() default 60;

    /** 时间窗口内最大请求数 */
    int count() default 100;

    /** 限流key前缀，默认使用方法全限定名 */
    String key() default "";

    /** 限流提示消息 */
    String message() default "请求过于频繁，请稍后再试";
}
