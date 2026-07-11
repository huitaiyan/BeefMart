package com.yuanhaoran.aspect;

import com.yuanhaoran.annotation.RateLimit;
import com.yuanhaoran.exception.RateLimitException;
import com.yuanhaoran.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 限流切面
 * 优先使用 Redis 计数，Redis 不可用时降级为本地内存计数
 */
@Slf4j
@Aspect
@Component
public class RateLimitAspect {

    @Autowired(required = false)
    private RedisUtils redisUtils;

    /** 本地限流计数器（Redis 不可用时降级使用） */
    private final ConcurrentHashMap<String, WindowCounter> localCounters = new ConcurrentHashMap<>();

    @Before("@annotation(com.yuanhaoran.annotation.RateLimit)")
    public void checkRateLimit(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimit rateLimit = method.getAnnotation(RateLimit.class);

        int period = rateLimit.period();
        int count = rateLimit.count();
        String message = rateLimit.message();

        // 构建限流 key
        String key = rateLimit.key().isEmpty()
                ? "rate_limit:" + method.getDeclaringClass().getSimpleName() + "." + method.getName()
                : "rate_limit:" + rateLimit.key();

        boolean allowed;
        if (redisUtils != null) {
            allowed = checkWithRedis(key, period, count);
        } else {
            allowed = checkLocal(key, period, count);
        }

        if (!allowed) {
            log.warn("限流触发: key={}, period={}s, count={}", key, period, count);
            throw new RateLimitException(message);
        }
    }

    /**
     * Redis 滑动窗口计数
     */
    private boolean checkWithRedis(String key, int period, int maxCount) {
        try {
            long current = redisUtils.increment(key, 1L);
            if (current == 1) {
                redisUtils.expire(key, (long) period);
            }
            return current <= maxCount;
        } catch (Exception e) {
            log.warn("Redis 限流计数失败，降级为本地计数: {}", e.getMessage());
            return checkLocal(key, period, maxCount);
        }
    }

    /**
     * 本地内存滑动窗口计数
     */
    private boolean checkLocal(String key, int period, int maxCount) {
        WindowCounter counter = localCounters.compute(key, (k, v) -> {
            long now = System.currentTimeMillis();
            if (v == null || now - v.windowStart > period * 1000L) {
                return new WindowCounter(now, new AtomicInteger(1));
            }
            v.count.incrementAndGet();
            return v;
        });
        return counter.count.get() <= maxCount;
    }

    /** 本地窗口计数器 */
    private static class WindowCounter {
        final long windowStart;
        final AtomicInteger count;

        WindowCounter(long windowStart, AtomicInteger count) {
            this.windowStart = windowStart;
            this.count = count;
        }
    }
}
