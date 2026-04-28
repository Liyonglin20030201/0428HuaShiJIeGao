package com.artist.platform.controller;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.artist.platform.common.Result;
import com.artist.platform.dto.ChatMessageDTO;
import com.artist.platform.dto.ChatRoomDTO;
import com.artist.platform.entity.ChatMessage;
import com.artist.platform.entity.QuoteTemplate;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.ChatService;
import com.artist.platform.service.FileService;
import com.artist.platform.service.QuoteTemplateService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/chat")
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private FileService fileService;
    
    @Autowired
    private QuoteTemplateService quoteTemplateService;
    
    @PostMapping("/room")
    public Result<ChatRoomDTO> createOrGetChatRoom(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam String roomType,
            @RequestParam Long relatedId) {
        ChatRoomDTO room = chatService.createOrGetChatRoom(userDetails.getId(), roomType, relatedId);
        if (room == null) {
            return Result.error("无法创建聊天室");
        }
        return Result.success(room);
    }
    
    @GetMapping("/rooms")
    public Result<Page<ChatRoomDTO>> getMyChatRooms(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ChatRoomDTO> rooms = chatService.getUserChatRooms(userDetails.getId(), page, size);
        return Result.success(rooms, rooms.getTotal());
    }
    
    @GetMapping("/room/{roomId}")
    public Result<ChatRoomDTO> getChatRoom(
            @PathVariable Long roomId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        ChatRoomDTO room = chatService.getChatRoomById(roomId, userDetails.getId());
        return Result.success(room);
    }
    
    @PostMapping("/message/text")
    public Result<ChatMessage> sendTextMessage(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long roomId,
            @RequestParam String content) {
        if (StrUtil.isBlank(content)) {
            return Result.error("消息内容不能为空");
        }
        ChatMessage message = chatService.sendMessage(
                userDetails.getId(), roomId, "TEXT", content, null, null, null, null);
        return Result.success(message);
    }
    
    @PostMapping("/message/image")
    public Result<ChatMessage> sendImageMessage(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long roomId,
            @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择图片文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        long fileSize = file.getSize();
        
        String fileUrl;
        try {
            fileUrl = fileService.uploadFile(file, "chat/image");
        } catch (Exception e) {
            log.error("上传图片失败", e);
            return Result.error("上传图片失败：" + e.getMessage());
        }
        
        ChatMessage message = chatService.sendMessage(
                userDetails.getId(), roomId, "IMAGE", "[图片]", fileUrl, originalFilename, fileSize, null);
        return Result.success(message);
    }
    
    @PostMapping("/message/file")
    public Result<ChatMessage> sendFileMessage(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long roomId,
            @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        long fileSize = file.getSize();
        
        String fileUrl;
        try {
            fileUrl = fileService.uploadFile(file, "chat/file");
        } catch (Exception e) {
            log.error("上传文件失败", e);
            return Result.error("上传文件失败：" + e.getMessage());
        }
        
        ChatMessage message = chatService.sendMessage(
                userDetails.getId(), roomId, "FILE", "[文件]", fileUrl, originalFilename, fileSize, null);
        return Result.success(message);
    }
    
    @PostMapping("/message/preview")
    public Result<ChatMessage> sendPreviewFile(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long roomId,
            @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择预览文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        long fileSize = file.getSize();
        
        String fileUrl;
        try {
            fileUrl = fileService.uploadFile(file, "chat/preview");
        } catch (Exception e) {
            log.error("上传预览文件失败", e);
            return Result.error("上传预览文件失败：" + e.getMessage());
        }
        
        ChatMessage message = chatService.sendMessage(
                userDetails.getId(), roomId, "PREVIEW", "[预览文件]", fileUrl, originalFilename, fileSize, null);
        return Result.success(message);
    }
    
    @PostMapping("/message/template")
    public Result<ChatMessage> sendQuoteTemplate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long roomId,
            @RequestParam(required = false) Long templateId,
            @RequestParam(required = false) BigDecimal price,
            @RequestParam(required = false) Integer deliveryDays,
            @RequestParam(required = false) String description) {
        
        String quoteData;
        String content;
        
        if (templateId != null) {
            QuoteTemplate template = quoteTemplateService.getTemplateById(templateId, userDetails.getId());
            if (template == null) {
                return Result.error("报价模板不存在");
            }
            
            Map<String, Object> templateMap = new HashMap<>();
            templateMap.put("templateId", template.getId());
            templateMap.put("name", template.getName());
            templateMap.put("price", template.getPrice());
            templateMap.put("deliveryDays", template.getDeliveryDays());
            templateMap.put("description", template.getDescription());
            
            quoteData = JSONUtil.toJsonStr(templateMap);
            content = "【报价模板】" + template.getName() + " - 价格：" + template.getPrice() + "元，交付：" + template.getDeliveryDays() + "天";
        } else {
            if (price == null) {
                return Result.error("请输入报价价格");
            }
            
            Map<String, Object> quoteMap = new HashMap<>();
            quoteMap.put("price", price);
            quoteMap.put("deliveryDays", deliveryDays);
            quoteMap.put("description", description);
            
            quoteData = JSONUtil.toJsonStr(quoteMap);
            content = "【报价】价格：" + price + "元" + (deliveryDays != null ? "，交付：" + deliveryDays + "天" : "");
        }
        
        ChatMessage message = chatService.sendMessage(
                userDetails.getId(), roomId, "QUOTE_TEMPLATE", content, null, null, null, quoteData);
        return Result.success(message);
    }
    
    @GetMapping("/messages/{roomId}")
    public Result<Page<ChatMessageDTO>> getMessageHistory(
            @PathVariable Long roomId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<ChatMessageDTO> messages = chatService.getMessageHistory(userDetails.getId(), roomId, page, size);
        
        chatService.markRoomMessagesAsRead(roomId, userDetails.getId());
        
        return Result.success(messages, messages.getTotal());
    }
    
    @PutMapping("/message/read/{messageId}")
    public Result<Boolean> markMessageAsRead(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean result = chatService.markMessageAsRead(messageId, userDetails.getId());
        return Result.success(result);
    }
    
    @PutMapping("/room/read/{roomId}")
    public Result<Boolean> markRoomMessagesAsRead(
            @PathVariable Long roomId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean result = chatService.markRoomMessagesAsRead(roomId, userDetails.getId());
        return Result.success(result);
    }
    
    @GetMapping("/unread-count")
    public Result<Map<String, Integer>> getUnreadMessageCount(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        int count = chatService.getUnreadMessageCount(userDetails.getId());
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
    
    @DeleteMapping("/message/{messageId}")
    public Result<Boolean> withdrawMessage(
            @PathVariable Long messageId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean result = chatService.withdrawMessage(messageId, userDetails.getId());
        return Result.success(result);
    }
}
