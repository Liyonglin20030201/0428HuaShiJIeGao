package com.artist.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customer_favorite_artist")
public class CustomerFavoriteArtist extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    private Long customerId;
    
    private Long artistId;
}
