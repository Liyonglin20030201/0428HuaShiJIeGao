package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("artist_level")
public class ArtistLevel extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private String levelCode;
    
    private String levelName;
    
    private Integer minOrders;
    
    private BigDecimal minGoodRate;
    
    private BigDecimal minOnTimeRate;
    
    private Integer maxBreachCount;
    
    private Integer recommendWeight;
    
    private BigDecimal withdrawFeeRate;
    
    private Integer maxConcurrentOrders;
}
