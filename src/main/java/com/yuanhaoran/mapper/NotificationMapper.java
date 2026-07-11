package com.yuanhaoran.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuanhaoran.entity.Notification;

import java.util.List;

/**
 * 通知Mapper
 */
public interface NotificationMapper extends BaseMapper<Notification> {

    /**
     * 根据用户ID获取通知列表
     * @param userId 用户ID
     * @return 通知列表
     */
    List<Notification> selectByUserId(Long userId);

    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    Integer selectUnreadCount(Long userId);
    
    /**
     * 删除用户所有已读通知
     * @param userId 用户ID
     * @return 删除的通知数量
     */
    Integer deleteReadByUserId(Long userId);

}
