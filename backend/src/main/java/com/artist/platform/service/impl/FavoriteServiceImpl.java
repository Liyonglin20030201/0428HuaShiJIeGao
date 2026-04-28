package com.artist.platform.service.impl;

import com.artist.platform.entity.ArtistFavoriteRequirement;
import com.artist.platform.entity.CustomerFavoriteArtist;
import com.artist.platform.mapper.ArtistFavoriteRequirementMapper;
import com.artist.platform.mapper.CustomerFavoriteArtistMapper;
import com.artist.platform.service.FavoriteService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class FavoriteServiceImpl implements FavoriteService {
    
    @Autowired
    private ArtistFavoriteRequirementMapper artistFavoriteRequirementMapper;
    
    @Autowired
    private CustomerFavoriteArtistMapper customerFavoriteArtistMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFavoriteRequirement(Long artistId, Long requirementId) {
        ArtistFavoriteRequirement favorite = artistFavoriteRequirementMapper.selectOne(
                new LambdaQueryWrapper<ArtistFavoriteRequirement>()
                        .eq(ArtistFavoriteRequirement::getArtistId, artistId)
                        .eq(ArtistFavoriteRequirement::getRequirementId, requirementId)
                        .eq(ArtistFavoriteRequirement::getDeleted, 0)
        );
        
        if (favorite != null) {
            artistFavoriteRequirementMapper.deleteById(favorite.getId());
            log.info("画师{}取消收藏需求{}", artistId, requirementId);
            return false;
        } else {
            ArtistFavoriteRequirement newFavorite = new ArtistFavoriteRequirement();
            newFavorite.setArtistId(artistId);
            newFavorite.setRequirementId(requirementId);
            artistFavoriteRequirementMapper.insert(newFavorite);
            log.info("画师{}收藏需求{}", artistId, requirementId);
            return true;
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleFavoriteArtist(Long customerId, Long artistId) {
        CustomerFavoriteArtist favorite = customerFavoriteArtistMapper.selectOne(
                new LambdaQueryWrapper<CustomerFavoriteArtist>()
                        .eq(CustomerFavoriteArtist::getCustomerId, customerId)
                        .eq(CustomerFavoriteArtist::getArtistId, artistId)
                        .eq(CustomerFavoriteArtist::getDeleted, 0)
        );
        
        if (favorite != null) {
            customerFavoriteArtistMapper.deleteById(favorite.getId());
            log.info("客户{}取消收藏画师{}", customerId, artistId);
            return false;
        } else {
            CustomerFavoriteArtist newFavorite = new CustomerFavoriteArtist();
            newFavorite.setCustomerId(customerId);
            newFavorite.setArtistId(artistId);
            customerFavoriteArtistMapper.insert(newFavorite);
            log.info("客户{}收藏画师{}", customerId, artistId);
            return true;
        }
    }
    
    @Override
    public boolean isFavoriteRequirement(Long artistId, Long requirementId) {
        return artistFavoriteRequirementMapper.selectCount(
                new LambdaQueryWrapper<ArtistFavoriteRequirement>()
                        .eq(ArtistFavoriteRequirement::getArtistId, artistId)
                        .eq(ArtistFavoriteRequirement::getRequirementId, requirementId)
                        .eq(ArtistFavoriteRequirement::getDeleted, 0)
        ) > 0;
    }
    
    @Override
    public boolean isFavoriteArtist(Long customerId, Long artistId) {
        return customerFavoriteArtistMapper.selectCount(
                new LambdaQueryWrapper<CustomerFavoriteArtist>()
                        .eq(CustomerFavoriteArtist::getCustomerId, customerId)
                        .eq(CustomerFavoriteArtist::getArtistId, artistId)
                        .eq(CustomerFavoriteArtist::getDeleted, 0)
        ) > 0;
    }
    
    @Override
    public Page<ArtistFavoriteRequirement> getArtistFavorites(Long artistId, int page, int size) {
        Page<ArtistFavoriteRequirement> pageObj = new Page<>(page, size);
        return artistFavoriteRequirementMapper.selectPage(pageObj,
                new LambdaQueryWrapper<ArtistFavoriteRequirement>()
                        .eq(ArtistFavoriteRequirement::getArtistId, artistId)
                        .eq(ArtistFavoriteRequirement::getDeleted, 0)
                        .orderByDesc(ArtistFavoriteRequirement::getCreateTime)
        );
    }
    
    @Override
    public Page<CustomerFavoriteArtist> getCustomerFavorites(Long customerId, int page, int size) {
        Page<CustomerFavoriteArtist> pageObj = new Page<>(page, size);
        return customerFavoriteArtistMapper.selectPage(pageObj,
                new LambdaQueryWrapper<CustomerFavoriteArtist>()
                        .eq(CustomerFavoriteArtist::getCustomerId, customerId)
                        .eq(CustomerFavoriteArtist::getDeleted, 0)
                        .orderByDesc(CustomerFavoriteArtist::getCreateTime)
        );
    }
    
    @Override
    public long getFavoriteArtistCount(Long artistId) {
        return customerFavoriteArtistMapper.selectCount(
                new LambdaQueryWrapper<CustomerFavoriteArtist>()
                        .eq(CustomerFavoriteArtist::getArtistId, artistId)
                        .eq(CustomerFavoriteArtist::getDeleted, 0)
        );
    }
}
