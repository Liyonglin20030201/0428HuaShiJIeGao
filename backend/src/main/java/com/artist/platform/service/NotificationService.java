package com.artist.platform.service;

import com.artist.platform.dto.MessageDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface NotificationService {
    
    Page<MessageDTO> getUserNotifications(Long userId, int page, int size, Integer isRead);
    
    MessageDTO getNotificationById(Long notificationId, Long userId);
    
    boolean markAsRead(Long notificationId, Long userId);
    
    boolean markAllAsRead(Long userId);
    
    int getUnreadCount(Long userId);
    
    boolean deleteNotification(Long notificationId, Long userId);
}
