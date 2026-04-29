package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("orders")
public class Orders extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String orderNo;
    
    private Long requirementId;
    
    private Long quoteId;
    
    private Long customerId;
    
    private Long artistId;
    
    private String title;
    
    private String description;
    
    private BigDecimal totalAmount;
    
    private BigDecimal depositAmount;
    
    private BigDecimal balanceAmount;
    
    private Integer deliveryDays;
    
    private Integer status;
}
