package com.yuanhaoran.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商品VO
 */
@Data
public class ProductVO {

    private Long id;

    private String name;

    private Long categoryId;

    private String categoryName;

    private BigDecimal price;

    private Integer stock;

    private String description;

    private String image;

    private String images;

    private String part;

    private String grade;

    private String traceabilityInfo;

    private Integer status;

    private Date createTime;

    /**
     * 商品规格列表
     */
    private List<ProductSkuVO> skus;

}