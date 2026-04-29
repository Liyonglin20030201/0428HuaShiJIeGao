package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("draft_annotation")
public class DraftAnnotation extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long shareId;
    
    private Long draftId;
    
    private Long customerId;
    
    private String annotationText;
    
    private BigDecimal positionX;
    
    private BigDecimal positionY;
    
    private String color;
    
    private Integer pageNumber;
    
    private Integer isResolved;
    
    private LocalDateTime resolvedTime;
}
