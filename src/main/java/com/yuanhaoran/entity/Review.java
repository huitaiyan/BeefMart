package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

/**
 * 商品评价实体
 */
@Data
@TableName("review")
public class Review {
    /**
     * 评价ID
     */
    @TableId
    private Long id;
    
    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 订单ID
     */
    @TableField("order_id")
    private Long orderId;
    
    /**
     * 订单项ID
     */
    @TableField("order_item_id")
    private Long orderItemId;
    
    /**
     * 评分（1-5星）
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 评价图片（多个图片用逗号分隔）
     */
    @TableField("image_urls")
    private String imageUrls;
    
    /**
     * 是否匿名评价
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous;
    
    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;
    
    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;
}