package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("submission")
public class Submission extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    
    private Long artistId;
    
    private Integer version;
    
    private String description;
    
    private String previewImages;
    
    private String sourceFiles;
    
    private Integer isAccepted;
}
