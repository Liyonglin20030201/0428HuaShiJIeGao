package com.artist.platform.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RequirementDTO {
    
    private Long id;
    
    private Long customerId;
    
    private String customerName;
    
    private String customerAvatar;
    
    private String title;
    
    private String description;
    
    private String category;
    
    private BigDecimal budgetMin;
    
    private BigDecimal budgetMax;
    
    private LocalDate deadline;
    
    private List<String> referenceImages;
    
    private List<String> tags;
    
    private Integer status;
    
    private Integer isPublic;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
