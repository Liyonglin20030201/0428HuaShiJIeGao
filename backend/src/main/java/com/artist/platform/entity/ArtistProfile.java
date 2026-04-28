package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("artist_profile")
public class ArtistProfile extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    
    private String intro;
    
    private String specialties;
    
    private Integer experienceYears;
    
    private Integer portfolioCount;
    
    private Integer completeOrders;
    
    private BigDecimal avgRating;
}
