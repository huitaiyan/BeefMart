package com.yuanhaoran.service;

import com.yuanhaoran.entity.Notification;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 通知服务接口
 */
public interface NotificationService extends IService<Notification> {

    /**
     * 发送通知
     * @param notification 通知信息
     * @return 是否发送成功
     */
    boolean sendNotification(Notification notification);

    /**
     * 标记通知为已读
     * @param id 通知ID
     * @return 是否标记成功
     */
    boolean markAsRead(Long id);

    /**
     * 标记用户所有通知为已读
     * @param userId 用户ID
     * @return 是否标记成功
     */
    boolean markAllAsRead(Long userId);

    /**
     * 根据用户ID获取通知列表
     * @param userId 用户ID
     * @return 通知列表
     */
    List<Notification> getNotificationsByUserId(Long userId);

    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    Integer getUnreadCount(Long userId);
    
    /**
     * 删除通知
     * @param id 通知ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean deleteNotification(Long id, Long userId);
    
    /**
     * 批量删除已读通知
     * @param userId 用户ID
     * @return 删除的通知数量
     */
    Integer deleteReadNotifications(Long userId);

    /**
     * 向所有用户发送公告类通知（如首页公告保存时）
     * @param title 标题
     * @param content 内容
     * @return 成功发送的用户数
     */
    int sendAnnouncementToAllUsers(String title, String content);

}
