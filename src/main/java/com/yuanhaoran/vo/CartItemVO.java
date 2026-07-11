package com.yuanhaoran.vo;

import com.yuanhaoran.entity.CartItem;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车商品视图对象，包含库存信息
 */
@Data
public class CartItemVO extends CartItem {

    /**
     * 商品库存
     */
    private Integer stock;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 商品图片
     */
    private String image;

    /**
     * 商品单价
     */
    private BigDecimal price;

    /**
     * 商品数量
     */
    private Integer quantity;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

}
