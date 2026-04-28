package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("balance_record")
public class BalanceRecord extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    
    private BigDecimal amount;
    
    private String type;
    
    private Long relatedId;
    
    private String description;
}
