package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_message")
public class ChatMessage extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String messageNo;
    
    private Long roomId;
    
    private Long senderId;
    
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
}
