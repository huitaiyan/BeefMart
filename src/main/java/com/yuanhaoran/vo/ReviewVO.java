package com.yuanhaoran.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 评价VO
 */
@Data
public class ReviewVO {
    /**
     * 评价ID（序列化为字符串，避免前端 JavaScript 大数精度丢失）
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品图片
     */
    private String productImage;
    
    /**
     * 商品规格
     */
    private String productSpec;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 是否匿名
     */
    private Boolean isAnonymous;
    
    /**
     * 评分（1-5星）
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 评价图片URL列表
     */
    private List<String> imageUrls;
    
    /**
     * 创建时间
     */
    private Date createTime;
    
    /**
     * 回复列表
     */
    private List<ReviewReplyVO> replies;
    
    /**
     * 评价回复VO
     */
    @Data
    public static class ReviewReplyVO {
        /**
         * 回复ID
         */
        private Long id;
        
        /**
         * 评价ID
         */
        private Long reviewId;
        
        /**
         * 回复用户ID
         */
        private Long userId;
        
        /**
         * 回复用户名
         */
        private String username;
        
        /**
         * 回复内容
         */
        private String content;
        
        /**
         * 创建时间
         */
        private Date createTime;
    }
}