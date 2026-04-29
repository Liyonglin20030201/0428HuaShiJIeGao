package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_room")
public class ChatRoom extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String roomNo;
    
    private String roomType;
    
    private Long relatedId;
    
    private Long customerId;
    
    private Long artistId;
    
    private String lastMessage;
    
    private LocalDateTime lastMessageTime;
    
    private Integer isActive;
}
