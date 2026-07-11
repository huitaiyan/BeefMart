package com.yuanhaoran.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单VO
 */
@Data
public class OrderVO {

    private Long id;

    private String orderNo;

    private Long userId;

    private String username;

    private BigDecimal totalAmount;

    private BigDecimal actualAmount;

    private Long couponId;

    private Integer status;

    private String statusText;

    private String paymentMethod;

    private Date paymentTime;

    private String consignee;

    private String consigneePhone;

    private String consigneeAddress;

    private String logisticsCompany;

    private String logisticsNo;

    private String expressStation;

    private String shipperName;

    private String shipperPhone;

    private String shipperAddress;

    private String remark;

    private Date createTime;

    private Date updateTime;

    private List<OrderItemVO> items;

    /** 订单使用的优惠券列表（用于详情页展示已选优惠券） */
    private List<CouponRecordVO> coupons;

    /**
     * 订单商品VO
     */
    @Data
    public static class OrderItemVO {

        private Long id;

        private Long productId;

        private String productName;

        private Long skuId;

        private String skuName;

        private BigDecimal price;

        private Integer quantity;

        private String image;

    }

    /**
     * 订单优惠券记录VO（用于详情页展示）
     */
    @Data
    public static class CouponRecordVO {
        private Long couponId;
        private Integer scopeType;
        private String couponName;
    }
}