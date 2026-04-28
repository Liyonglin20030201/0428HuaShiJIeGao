package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("artist_level_record")
public class ArtistLevelRecord extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long artistId;
    
    private String levelCode;
    
    private String levelName;
    
    private Integer totalOrders;
    
    private BigDecimal goodRate;
    
    private BigDecimal onTimeRate;
    
    private Integer breachCount;
    
    private Integer isCurrent;
}
