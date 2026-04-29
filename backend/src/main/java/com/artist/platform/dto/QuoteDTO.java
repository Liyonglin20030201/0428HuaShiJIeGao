package com.artist.platform.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class QuoteDTO {
    
    private Long id;
    
    private Long requirementId;
    
    private Long artistId;
    
    private String artistName;
    
    private String artistAvatar;
    
    private BigDecimal price;
    
    private BigDecimal depositRatio;
    
    private Integer deliveryDays;
    
    private String description;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
