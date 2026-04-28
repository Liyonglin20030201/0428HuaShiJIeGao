package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.MessageDTO;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.NotificationService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
public class MessageController {
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/list")
    public Result<Page<MessageDTO>> getMessages(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer isRead) {
        Page<MessageDTO> messages = notificationService.getUserNotifications(userDetails.getId(), page, size, isRead);
        return Result.success(messages, messages.getTotal());
    }
    
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadCount(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        int count = notificationService.getUnreadCount(userDetails.getId());
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<MessageDTO> getMessage(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        MessageDTO message = notificationService.getNotificationById(id, userDetails.getId());
        return Result.success(message);
    }
    
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean success = notificationService.markAsRead(id, userDetails.getId());
        if (success) {
            return Result.success();
        }
        return Result.error("标记已读失败");
    }
    
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean success = notificationService.markAllAsRead(userDetails.getId());
        if (success) {
            return Result.success();
        }
        return Result.error("标记全部已读失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteMessage(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean success = notificationService.deleteNotification(id, userDetails.getId());
        if (success) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}
