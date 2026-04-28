package com.artist.platform.service.impl;

import com.artist.platform.dto.MessageDTO;
import com.artist.platform.entity.Notification;
import com.artist.platform.mapper.NotificationMapper;
import com.artist.platform.service.NotificationService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    @Override
    public Page<MessageDTO> getUserNotifications(Long userId, int page, int size, Integer isRead) {
        Page<Notification> notificationPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        wrapper.eq(Notification::getDeleted, 0);
        
        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead);
        }
        
        wrapper.orderByDesc(Notification::getCreateTime);
        
        notificationMapper.selectPage(notificationPage, wrapper);
        
        Page<MessageDTO> dtoPage = new Page<>(notificationPage.getCurrent(), notificationPage.getSize(), notificationPage.getTotal());
        dtoPage.setRecords(notificationPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public MessageDTO getNotificationById(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectOne(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getId, notificationId)
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getDeleted, 0)
        );
        
        if (notification == null) {
            throw new IllegalArgumentException("通知不存在");
        }
        
        if (notification.getIsRead() == 0) {
            notification.setIsRead(1);
            notificationMapper.updateById(notification);
        }
        
        return convertToDTO(notification);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectOne(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getId, notificationId)
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getDeleted, 0)
        );
        
        if (notification == null) {
            return false;
        }
        
        notification.setIsRead(1);
        return notificationMapper.updateById(notification) > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAllAsRead(Long userId) {
        return notificationMapper.update(null,
                new LambdaUpdateWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getIsRead, 0)
                        .eq(Notification::getDeleted, 0)
                        .set(Notification::getIsRead, 1)
        ) > 0;
    }
    
    @Override
    public int getUnreadCount(Long userId) {
        return notificationMapper.selectCount(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getIsRead, 0)
                        .eq(Notification::getDeleted, 0)
        ).intValue();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectOne(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getId, notificationId)
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getDeleted, 0)
        );
        
        if (notification == null) {
            return false;
        }
        
        return notificationMapper.deleteById(notificationId) > 0;
    }
    
    private MessageDTO convertToDTO(Notification notification) {
        MessageDTO dto = new MessageDTO();
        BeanUtils.copyProperties(notification, dto);
        return dto;
    }
}
