package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("credit_record")
public class CreditRecord extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    
    private Integer amount;
    
    private String type;
    
    private Long relatedId;
    
    private String description;
}
