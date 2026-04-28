package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification")
public class Notification extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    
    private String title;
    
    private String content;
    
    private String type;
    
    private Long relatedId;
    
    private Integer isRead;
}
