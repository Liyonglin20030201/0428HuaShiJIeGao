package com.artist.platform.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatRoomDTO {
    
    private Long id;
    
    private String roomNo;
    
    private String roomType;
    
    private Long relatedId;
    
    private Long customerId;
    
    private String customerName;
    
    private String customerAvatar;
    
    private Long artistId;
    
    private String artistName;
    
    private String artistAvatar;
    
    private String lastMessage;
    
    private LocalDateTime lastMessageTime;
    
    private Integer isActive;
    
    private Integer unreadCount;
    
    private LocalDateTime createTime;
}
