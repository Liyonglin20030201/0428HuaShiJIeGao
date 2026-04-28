package com.artist.platform.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WithdrawDTO {
    
    private Long id;
    
    private String withdrawNo;
    
    private Long userId;
    
    private String userName;
    
    private String userAvatar;
    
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
    
    private LocalDateTime createTime;
}
