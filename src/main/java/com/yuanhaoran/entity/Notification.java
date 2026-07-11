package com.yuanhaoran.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知实体类
 */
@Data
@TableName("notification")
public class Notification {

    /**
     * 通知ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（NULL表示系统通知）
     */
    private Long userId;

    /**
     * 通知类型（1：订单通知，2：活动提醒，3：系统通知）
     */
    private Integer type;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /** 点击跳转类型：order=订单详情，notice=公共/公告详情 */
    private String linkType;

    /** 关联ID：订单ID 或 通知自身ID（公告详情时） */
    private Long linkId;

    /**
     * 是否已读（0：未读，1：已读）
     */
    private Integer isRead;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
