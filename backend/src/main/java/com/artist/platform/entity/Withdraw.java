package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("withdraw")
public class Withdraw extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String withdrawNo;
    
    private Long userId;
    
    private BigDecimal amount;
    
    private String bankName;
    
    private String bankAccount;
    
    private String accountName;
    
    private String alipayAccount;
    
    private String remark;
    
    private Integer status;
    
    private Long adminId;
    
    private String adminRemark;
    
    private LocalDateTime transferTime;
}
