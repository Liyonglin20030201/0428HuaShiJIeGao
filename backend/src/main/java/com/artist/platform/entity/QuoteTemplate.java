package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quote_template")
public class QuoteTemplate extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long artistId;
    
    private String name;
    
    private BigDecimal price;
    
    private Integer deliveryDays;
    
    private String description;
    
    private Integer isDefault;
}
