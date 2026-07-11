package com.yuanhaoran.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品规格VO
 */
@Data
public class ProductSkuVO {

    private Long id;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 规格名称
     */
    private String skuName;

    /**
     * 规格价格
     */
    private BigDecimal price;

    /**
     * 规格库存
     */
    private Integer stock;

    /**
     * 规格描述
     */
    private String description;

    /**
     * 规格图片
     */
    private String image;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

}