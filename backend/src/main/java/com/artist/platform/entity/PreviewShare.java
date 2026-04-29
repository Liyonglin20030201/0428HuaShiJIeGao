package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("preview_share")
public class PreviewShare extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long draftId;
    
    private Long orderId;
    
    private Long artistId;
    
    private Long customerId;
    
    private String shareToken;
    
    private String shareUrl;
    
    private LocalDateTime expireTime;
    
    private Integer viewCount;
    
    private Integer isActive;
    
    private Integer watermarkEnabled;
}
