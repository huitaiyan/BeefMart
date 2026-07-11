package com.yuanhaoran.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.List;

/**
 * 创建评价DTO
 */
@Data
public class ReviewCreateDTO {
    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    
    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    /**
     * 订单项ID
     */
    @NotNull(message = "订单项ID不能为空")
    private Long orderItemId;
    
    /**
     * 评分（1-5星）
     */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1星")
    @Max(value = 5, message = "评分最高为5星")
    private Integer rating;
    
    /**
     * 评价内容
     */
    @NotBlank(message = "评价内容不能为空")
    private String content;
    
    /**
     * 评价图片URL列表
     */
    private List<String> imageUrls;
    
    /**
     * 是否匿名评价
     */
    private Boolean isAnonymous = false;
}