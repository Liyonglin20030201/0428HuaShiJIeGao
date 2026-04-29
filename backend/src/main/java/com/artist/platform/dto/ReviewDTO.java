package com.artist.platform.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewDTO {
    
    private Long id;
    
    private Long orderId;
    
    private Long customerId;
    
    private String customerName;
    
    private String customerAvatar;
    
    private Long artistId;
    
    private String artistName;
    
    private String artistAvatar;
    
    private Integer rating;
    
    private String content;
    
    private List<String> images;
    
    private Integer isAnonymous;
    
    private LocalDateTime createTime;
}
