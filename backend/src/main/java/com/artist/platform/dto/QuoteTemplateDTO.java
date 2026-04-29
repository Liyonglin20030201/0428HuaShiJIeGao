package com.artist.platform.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class QuoteTemplateDTO {
    
    private Long id;
    
    private Long artistId;
    
    private String name;
    
    private BigDecimal price;
    
    private Integer deliveryDays;
    
    private String description;
    
    private Integer isDefault;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
