package com.artist.platform.service;

import com.artist.platform.entity.ArtistFavoriteRequirement;
import com.artist.platform.entity.CustomerFavoriteArtist;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface FavoriteService {
    
    boolean toggleFavoriteRequirement(Long artistId, Long requirementId);
    
    boolean toggleFavoriteArtist(Long customerId, Long artistId);
    
    boolean isFavoriteRequirement(Long artistId, Long requirementId);
    
    boolean isFavoriteArtist(Long customerId, Long artistId);
    
    Page<ArtistFavoriteRequirement> getArtistFavorites(Long artistId, int page, int size);
    
    Page<CustomerFavoriteArtist> getCustomerFavorites(Long customerId, int page, int size);
    
    long getFavoriteArtistCount(Long artistId);
}
