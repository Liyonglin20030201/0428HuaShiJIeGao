package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("blacklist")
public class Blacklist extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    
    private String reason;
    
    private Long disputeId;
    
    private Long adminId;
    
    private Integer isPermanent;
    
    private LocalDateTime expireTime;
}
