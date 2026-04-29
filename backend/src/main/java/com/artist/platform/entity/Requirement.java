package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("requirement")
public class Requirement extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long customerId;
    
    private String title;
    
    private String description;
    
    private String category;
    
    private BigDecimal budgetMin;
    
    private BigDecimal budgetMax;
    
    private LocalDate deadline;
    
    private String referenceImages;
    
    private String tags;
    
    private Integer status;
    
    private Integer isPublic;
}
