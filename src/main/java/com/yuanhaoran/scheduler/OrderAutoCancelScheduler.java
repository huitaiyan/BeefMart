package com.yuanhaoran.scheduler;

import com.yuanhaoran.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 自动取消超时未支付订单：
 * - 每隔一段时间扫描 status=0 且创建时间超过阈值的订单
 * - 取消订单、释放库存、释放锁定优惠券（不会回退已使用优惠券）
 * - 测试环境可通过 order.auto-cancel.enabled=false 关闭，避免空库报错
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "order.auto-cancel", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OrderAutoCancelScheduler {

    @Autowired
    private OrderService orderService;

    /**
     * 超时分钟数（默认30分钟）
     */
    @Value("${order.auto-cancel.timeout-minutes:30}")
    private int timeoutMinutes;

    /**
     * 扫描间隔（默认每60秒跑一次）
     */
    @Scheduled(fixedDelayString = "${order.auto-cancel.delay-ms:60000}")
    public void cancelExpiredUnpaidOrders() {
        try {
            int cancelled = orderService.cancelExpiredUnpaidOrders(timeoutMinutes);
            if (cancelled > 0) {
                log.info("自动取消超时未支付订单完成，本轮取消数量={}", cancelled);
            }
        } catch (Exception e) {
            log.error("自动取消超时未支付订单任务失败：{}", e.getMessage(), e);
        }
    }
}

