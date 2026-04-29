package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dispute")
public class Dispute extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String disputeNo;
    
    private Long orderId;
    
    private Long initiatorId;
    
    private String initiatorType;
    
    private Long respondentId;
    
    private String title;
    
    private String description;
    
    private String disputeType;
    
    private String evidenceUrls;
    
    private String status;
    
    private Long assignedAdminId;
    
    private String processContent;
    
    private String result;
    
    private BigDecimal refundAmount;
    
    private Integer deductCreditInitiator;
    
    private Integer deductCreditRespondent;
    
    private Integer addToBlacklistInitiator;
    
    private Integer addToBlacklistRespondent;
    
    private LocalDateTime processTime;
}
