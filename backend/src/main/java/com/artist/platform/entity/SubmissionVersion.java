package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("submission_version")
public class SubmissionVersion extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    
    private Long artistId;
    
    private String versionName;
    
    private Integer versionNumber;
    
    private String description;
    
    private String fileUrl;
    
    private String thumbnailUrl;
    
    private Long fileSize;
    
    private String fileType;
    
    private String previewUrl;
    
    private Integer isFinal;
    
    private Integer depositPaid;
    
    private Integer finalPaid;
    
    private String blockchainProof;
    
    private String timestampProof;
}
