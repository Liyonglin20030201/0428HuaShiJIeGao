package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dispute_evidence")
public class DisputeEvidence extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long disputeId;
    
    private String evidenceType;
    
    private Long relatedId;
    
    private String description;
    
    private String fileUrl;
}
