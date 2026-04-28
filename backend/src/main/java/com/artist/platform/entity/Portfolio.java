package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("portfolio")
public class Portfolio extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long artistId;
    
    private String title;
    
    private String description;
    
    private String coverImage;
    
    private String images;
    
    private String tags;
    
    private String priceRange;
    
    private Integer viewCount;
    
    private Integer likeCount;
    
    private Integer isPublic;
}
