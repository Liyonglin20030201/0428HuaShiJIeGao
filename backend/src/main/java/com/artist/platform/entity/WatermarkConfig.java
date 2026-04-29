package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("watermark_config")
public class WatermarkConfig extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long artistId;
    
    private String watermarkText;
    
    private Integer includeCustomerId;
    
    private Integer includeTimestamp;
    
    private String watermarkPosition;
    
    private BigDecimal watermarkOpacity;
    
    private String watermarkColor;
    
    private BigDecimal previewResolutionScale;
}
