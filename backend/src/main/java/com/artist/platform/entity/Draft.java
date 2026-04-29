package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("draft")
public class Draft extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long artistId;
    
    private Long orderId;
    
    private String title;
    
    private String versionName;
    
    private String content;
    
    private String fileUrl;
    
    private String thumbnailUrl;
    
    private Long fileSize;
    
    private String fileType;
    
    private Integer isPrivate;
    
    private Long parentId;
    
    private Integer versionNumber;
}
