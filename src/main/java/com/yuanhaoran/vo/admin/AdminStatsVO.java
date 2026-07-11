package com.yuanhaoran.vo.admin;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理后台统计数据
 */
@Data
public class AdminStatsVO {
    private Long usersTotal;
    private Long productsTotal;
    private Long ordersTotal;

    private Long ordersPending;
    private Long ordersPaid;
    private Long ordersShipped;
    private Long ordersToReview;
    private Long ordersCompleted;
    private Long ordersCancelled;

    /**
     * 累计成交额（按 actual_amount 汇总，排除待付款/已取消）
     */
    private BigDecimal paidAmountTotal;
}

