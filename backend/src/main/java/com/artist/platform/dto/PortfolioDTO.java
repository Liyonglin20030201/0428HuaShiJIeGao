package com.artist.platform.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PortfolioDTO {
    
    private Long id;
    
    private Long artistId;
    
    private String artistName;
    
    private String artistAvatar;
    
    private String title;
    
    private String description;
    
    private String coverImage;
    
    private List<String> images;
    
    private List<String> tags;
    
    private String priceRange;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer isPublic;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
