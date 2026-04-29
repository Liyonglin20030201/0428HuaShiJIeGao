package com.artist.platform.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDTO {
    
    private Long id;
    
    private String orderNo;
    
    private Long requirementId;
    
    private Long quoteId;
    
    private Long customerId;
    
    private String customerName;
    
    private String customerAvatar;
    
    private Long artistId;
    
    private String artistName;
    
    private String artistAvatar;
    
    private String title;
    
    private String description;
    
    private BigDecimal totalAmount;
    
    private BigDecimal depositAmount;
    
    private BigDecimal balanceAmount;
    
    private Integer deliveryDays;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
