package com.artist.platform.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessageDTO {
    
    private Long id;
    
    private String messageNo;
    
    private Long roomId;
    
    private Long senderId;
    
    private String senderName;
    
    private String senderAvatar;
    
    private Long receiverId;
    
    private String messageType;
    
    private String content;
    
    private String fileUrl;
    
    private String fileName;
    
    private Long fileSize;
    
    private String quoteData;
    
    private Integer isRead;
    
    private LocalDateTime readTime;
    
    private Integer isWithdrawn;
    
    private LocalDateTime createTime;
}
