package com.artist.platform.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class MessageDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long id;
    
    private Long userId;
    
    private String title;
    
    private String content;
    
    private String type;
    
    private Long relatedId;
    
    private Integer isRead;
    
    private LocalDateTime createTime;
}
