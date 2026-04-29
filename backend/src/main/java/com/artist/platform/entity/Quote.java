package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quote")
public class Quote extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long requirementId;
    
    private Long artistId;
    
    private BigDecimal price;
    
    private BigDecimal depositRatio;
    
    private Integer deliveryDays;
    
    private String description;
    
    private Integer status;
}
