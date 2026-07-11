package com.yuanhaoran.dto.admin;

import com.yuanhaoran.entity.ProductSku;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理员-商品新增/修改 DTO（简化：只维护必要字段）
 */
@Data
public class AdminProductSaveDTO {
    private Long id;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private Integer stock;
    private String description;
    /**
     * 商品主图：建议存 OSS URL
     */
    private String image;
    private String part;
    private String grade;
    private String traceabilityInfo;
    private Integer status;
    /**
     * 商品规格列表
     */
    private List<ProductSku> skus;
}

