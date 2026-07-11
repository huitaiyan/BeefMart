package com.yuanhaoran.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单创建DTO
 */
@Data
public class OrderCreateDTO {

    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;

    @NotEmpty(message = "商品列表不能为空")
    private List<OrderItemDTO> items;

    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;

    private Long couponId;

    /**
     * 优惠券叠加（最小风险：最多2张）。
     * 兼容老字段 couponId：若 couponIds 为空，则仍按 couponId 处理。
     */
    private List<Long> couponIds;

    private String remark;

    // 从购物车创建订单时，记录购物车商品ID列表
    private List<Long> cartItemIds;

    /**
     * 订单商品DTO
     */
    @Data
    public static class OrderItemDTO {

        @NotNull(message = "商品ID不能为空")
        private Long productId;

        // 允许skuId为null，系统会自动选择第一个可用规格
        private Long skuId;

        @NotNull(message = "商品数量不能为空")
        private Integer quantity;

    }

}