package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("review")
public class Review extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    
    private Long customerId;
    
    private Long artistId;
    
    private Integer rating;
    
    private String content;
    
    private String images;
    
    private Integer isAnonymous;
}
