package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

/**
 * 评价回复实体
 */
@Data
@TableName("review_reply")
public class ReviewReply {
    /**
     * 回复ID
     */
    @TableId
    private Long id;
    
    /**
     * 评价ID
     */
    @TableField("review_id")
    private Long reviewId;
    
    /**
     * 回复用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 回复内容
     */
    private String content;
    
    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;
}