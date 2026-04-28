package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment")
public class Payment extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String paymentNo;
    
    private Long orderId;
    
    private Long userId;
    
    private BigDecimal amount;
    
    private String paymentType;
    
    private String payMethod;
    
    private String tradeNo;
    
    private Integer status;
    
    private LocalDateTime paidTime;
}
