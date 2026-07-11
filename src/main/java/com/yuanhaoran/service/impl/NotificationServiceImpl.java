package com.yuanhaoran.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yuanhaoran.entity.Notification;
import com.yuanhaoran.entity.User;
import com.yuanhaoran.mapper.NotificationMapper;
import com.yuanhaoran.mapper.UserMapper;
import com.yuanhaoran.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通知服务实现类
 */
@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 发送通知
     * @param notification 通知信息
     * @return 是否发送成功
     */
    @Override
    public boolean sendNotification(Notification notification) {
        notification.setCreateTime(LocalDateTime.now());
        notification.setUpdateTime(LocalDateTime.now());
        notification.setIsRead(0); // 初始状态为未读
        return save(notification);
    }

    /**
     * 标记通知为已读
     * @param id 通知ID
     * @return 是否标记成功
     */
    @Override
    public boolean markAsRead(Long id) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setIsRead(1);
        notification.setUpdateTime(LocalDateTime.now());
        return updateById(notification);
    }

    /**
     * 标记用户所有通知为已读
     * @param userId 用户ID
     * @return 是否标记成功
     */
    @Override
    public boolean markAllAsRead(Long userId) {
        List<Notification> notifications = baseMapper.selectByUserId(userId);
        for (Notification notification : notifications) {
            if (notification.getIsRead() != null && notification.getIsRead() == 0) {
                notification.setIsRead(1);
                notification.setUpdateTime(LocalDateTime.now());
                updateById(notification);
            }
        }
        return true;
    }

    /**
     * 根据用户ID获取通知列表
     * @param userId 用户ID
     * @return 通知列表
     */
    @Override
    public List<Notification> getNotificationsByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }

    /**
     * 获取用户未读通知数量
     * @param userId 用户ID
     * @return 未读通知数量
     */
    @Override
    public Integer getUnreadCount(Long userId) {
        return baseMapper.selectUnreadCount(userId);
    }
    
    /**
     * 删除通知
     * @param id 通知ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    @Override
    public boolean deleteNotification(Long id, Long userId) {
        // 检查通知是否存在且属于当前用户
        Notification notification = baseMapper.selectById(id);
        if (notification == null || !userId.equals(notification.getUserId())) {
            return false;
        }
        // 删除通知
        return removeById(id);
    }
    
    /**
     * 批量删除已读通知
     * @param userId 用户ID
     * @return 删除的通知数量
     */
    @Override
    public Integer deleteReadNotifications(Long userId) {
        // 删除用户所有已读通知
        return baseMapper.deleteReadByUserId(userId);
    }

    @Override
    public int sendAnnouncementToAllUsers(String title, String content) {
        if (title == null) title = "系统公告";
        if (content == null) content = "";
        List<User> users = userMapper.selectList(null);
        int count = 0;
        for (User u : users) {
            if (u == null || u.getId() == null) continue;
            Notification n = new Notification();
            n.setUserId(u.getId());
            n.setType(2); // 活动/公告
            n.setTitle(title);
            n.setContent(content);
            n.setLinkType("notice");
            if (save(n)) {
                n.setLinkId(n.getId());
                updateById(n);
                count++;
            }
        }
        return count;
    }

}
