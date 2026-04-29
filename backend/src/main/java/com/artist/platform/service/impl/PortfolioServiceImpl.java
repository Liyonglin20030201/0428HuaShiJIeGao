package com.artist.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.artist.platform.dto.PortfolioDTO;
import com.artist.platform.entity.ArtistProfile;
import com.artist.platform.entity.CustomerFavoriteArtist;
import com.artist.platform.entity.Notification;
import com.artist.platform.entity.Portfolio;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.ArtistProfileMapper;
import com.artist.platform.mapper.CustomerFavoriteArtistMapper;
import com.artist.platform.mapper.NotificationMapper;
import com.artist.platform.mapper.PortfolioMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.mq.MessageProducer;
import com.artist.platform.mq.OrderMessage;
import com.artist.platform.service.PortfolioService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PortfolioServiceImpl implements PortfolioService {
    
    @Autowired
    private PortfolioMapper portfolioMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ArtistProfileMapper artistProfileMapper;
    
    @Autowired
    private CustomerFavoriteArtistMapper customerFavoriteArtistMapper;
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    @Autowired
    private MessageProducer messageProducer;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Portfolio createPortfolio(Long artistId, PortfolioDTO portfolioDTO) {
        Portfolio portfolio = new Portfolio();
        portfolio.setArtistId(artistId);
        portfolio.setTitle(portfolioDTO.getTitle());
        portfolio.setDescription(portfolioDTO.getDescription());
        portfolio.setCoverImage(portfolioDTO.getCoverImage());
        
        if (portfolioDTO.getImages() != null) {
            portfolio.setImages(JSONUtil.toJsonStr(portfolioDTO.getImages()));
        }
        if (portfolioDTO.getTags() != null) {
            portfolio.setTags(String.join(",", portfolioDTO.getTags()));
        }
        
        portfolio.setPriceRange(portfolioDTO.getPriceRange());
        portfolio.setViewCount(0);
        portfolio.setLikeCount(0);
        portfolio.setIsPublic(portfolioDTO.getIsPublic() != null ? portfolioDTO.getIsPublic() : 1);
        
        portfolioMapper.insert(portfolio);
        
        ArtistProfile profile = artistProfileMapper.selectOne(
                new LambdaQueryWrapper<ArtistProfile>().eq(ArtistProfile::getUserId, artistId)
        );
        if (profile != null) {
            profile.setPortfolioCount(profile.getPortfolioCount() + 1);
            artistProfileMapper.updateById(profile);
        }
        
        if (portfolio.getIsPublic() == 1) {
            sendNewPortfolioNotification(artistId, portfolio);
        }
        
        return portfolio;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Portfolio updatePortfolio(Long portfolioId, Long artistId, PortfolioDTO portfolioDTO) {
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio == null) {
            throw new IllegalArgumentException("作品不存在");
        }
        if (!portfolio.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权修改此作品");
        }
        
        String oldPriceRange = portfolio.getPriceRange();
        
        if (portfolioDTO.getTitle() != null) {
            portfolio.setTitle(portfolioDTO.getTitle());
        }
        if (portfolioDTO.getDescription() != null) {
            portfolio.setDescription(portfolioDTO.getDescription());
        }
        if (portfolioDTO.getCoverImage() != null) {
            portfolio.setCoverImage(portfolioDTO.getCoverImage());
        }
        if (portfolioDTO.getImages() != null) {
            portfolio.setImages(JSONUtil.toJsonStr(portfolioDTO.getImages()));
        }
        if (portfolioDTO.getTags() != null) {
            portfolio.setTags(String.join(",", portfolioDTO.getTags()));
        }
        if (portfolioDTO.getPriceRange() != null) {
            portfolio.setPriceRange(portfolioDTO.getPriceRange());
        }
        if (portfolioDTO.getIsPublic() != null) {
            portfolio.setIsPublic(portfolioDTO.getIsPublic());
        }
        
        portfolioMapper.updateById(portfolio);
        
        if (portfolio.getIsPublic() == 1 && portfolioDTO.getPriceRange() != null 
                && !portfolioDTO.getPriceRange().equals(oldPriceRange)) {
            sendPriceChangeNotification(artistId, portfolio, oldPriceRange, portfolioDTO.getPriceRange());
        }
        
        return portfolio;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePortfolio(Long portfolioId, Long artistId) {
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio == null) {
            throw new IllegalArgumentException("作品不存在");
        }
        if (!portfolio.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权删除此作品");
        }
        
        int result = portfolioMapper.deleteById(portfolioId);
        
        if (result > 0) {
            ArtistProfile profile = artistProfileMapper.selectOne(
                    new LambdaQueryWrapper<ArtistProfile>().eq(ArtistProfile::getUserId, artistId)
            );
            if (profile != null && profile.getPortfolioCount() > 0) {
                profile.setPortfolioCount(profile.getPortfolioCount() - 1);
                artistProfileMapper.updateById(profile);
            }
        }
        
        return result > 0;
    }
    
    @Override
    public PortfolioDTO getPortfolioById(Long portfolioId) {
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio == null) {
            throw new IllegalArgumentException("作品不存在");
        }
        
        return convertToDTO(portfolio);
    }
    
    @Override
    public Page<PortfolioDTO> getPublicPortfolios(int page, int size, String keyword, String tag) {
        Page<Portfolio> portfolioPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Portfolio> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Portfolio::getIsPublic, 1);
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(Portfolio::getTitle, keyword)
                    .or()
                    .like(Portfolio::getDescription, keyword)
            );
        }
        
        if (StrUtil.isNotBlank(tag)) {
            wrapper.like(Portfolio::getTags, tag);
        }
        
        wrapper.orderByDesc(Portfolio::getCreateTime);
        
        portfolioMapper.selectPage(portfolioPage, wrapper);
        
        Page<PortfolioDTO> dtoPage = new Page<>(portfolioPage.getCurrent(), portfolioPage.getSize(), portfolioPage.getTotal());
        dtoPage.setRecords(portfolioPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public Page<PortfolioDTO> getArtistPortfolios(Long artistId, int page, int size) {
        Page<Portfolio> portfolioPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Portfolio> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Portfolio::getArtistId, artistId);
        wrapper.orderByDesc(Portfolio::getCreateTime);
        
        portfolioMapper.selectPage(portfolioPage, wrapper);
        
        Page<PortfolioDTO> dtoPage = new Page<>(portfolioPage.getCurrent(), portfolioPage.getSize(), portfolioPage.getTotal());
        dtoPage.setRecords(portfolioPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseViewCount(Long portfolioId) {
        Portfolio portfolio = portfolioMapper.selectById(portfolioId);
        if (portfolio != null) {
            portfolio.setViewCount(portfolio.getViewCount() + 1);
            portfolioMapper.updateById(portfolio);
            return true;
        }
        return false;
    }
    
    private PortfolioDTO convertToDTO(Portfolio portfolio) {
        PortfolioDTO dto = new PortfolioDTO();
        BeanUtils.copyProperties(portfolio, dto);
        
        if (portfolio.getImages() != null) {
            dto.setImages(JSONUtil.parseArray(portfolio.getImages()).toList(String.class));
        }
        
        if (portfolio.getTags() != null) {
            dto.setTags(Arrays.asList(portfolio.getTags().split(",")));
        }
        
        User artist = userMapper.selectById(portfolio.getArtistId());
        if (artist != null) {
            dto.setArtistName(artist.getNickname() != null ? artist.getNickname() : artist.getUsername());
            dto.setArtistAvatar(artist.getAvatar());
        }
        
        return dto;
    }
    
    private void sendNewPortfolioNotification(Long artistId, Portfolio portfolio) {
        User artist = userMapper.selectById(artistId);
        String artistName = artist != null ? 
                (artist.getNickname() != null ? artist.getNickname() : artist.getUsername()) : "画师";
        
        List<CustomerFavoriteArtist> favorites = customerFavoriteArtistMapper.selectList(
                new LambdaQueryWrapper<CustomerFavoriteArtist>()
                        .eq(CustomerFavoriteArtist::getArtistId, artistId)
                        .eq(CustomerFavoriteArtist::getDeleted, 0)
        );
        
        for (CustomerFavoriteArtist favorite : favorites) {
            Long customerId = favorite.getCustomerId();
            
            Notification notification = new Notification();
            notification.setUserId(customerId);
            notification.setTitle("关注的画师发布新作品");
            notification.setContent("您关注的画师【" + artistName + "】发布了新作品【" + portfolio.getTitle() + "】，快来看看吧！");
            notification.setType("PORTFOLIO_NEW");
            notification.setRelatedId(portfolio.getId());
            notification.setIsRead(0);
            notificationMapper.insert(notification);
            
            OrderMessage message = OrderMessage.builder()
                    .orderId(portfolio.getId())
                    .orderNo("PORTFOLIO_" + portfolio.getId())
                    .oldStatus(0)
                    .newStatus(0)
                    .customerId(customerId)
                    .artistId(artistId)
                    .title("新作品通知")
                    .messageType("PORTFOLIO_NEW")
                    .build();
            
            messageProducer.sendNotificationMessage(message);
            
            log.info("已向客户{}发送新作品通知", customerId);
        }
    }
    
    private void sendPriceChangeNotification(Long artistId, Portfolio portfolio, String oldPriceRange, String newPriceRange) {
        User artist = userMapper.selectById(artistId);
        String artistName = artist != null ? 
                (artist.getNickname() != null ? artist.getNickname() : artist.getUsername()) : "画师";
        
        List<CustomerFavoriteArtist> favorites = customerFavoriteArtistMapper.selectList(
                new LambdaQueryWrapper<CustomerFavoriteArtist>()
                        .eq(CustomerFavoriteArtist::getArtistId, artistId)
                        .eq(CustomerFavoriteArtist::getDeleted, 0)
        );
        
        for (CustomerFavoriteArtist favorite : favorites) {
            Long customerId = favorite.getCustomerId();
            
            Notification notification = new Notification();
            notification.setUserId(customerId);
            notification.setTitle("关注的画师作品价格调整");
            notification.setContent("您关注的画师【" + artistName + "】的作品【" + portfolio.getTitle() + 
                    "】价格范围已调整：" + (oldPriceRange != null ? oldPriceRange : "无") + " → " + newPriceRange);
            notification.setType("PORTFOLIO_PRICE_CHANGE");
            notification.setRelatedId(portfolio.getId());
            notification.setIsRead(0);
            notificationMapper.insert(notification);
            
            OrderMessage message = OrderMessage.builder()
                    .orderId(portfolio.getId())
                    .orderNo("PORTFOLIO_" + portfolio.getId())
                    .oldStatus(0)
                    .newStatus(0)
                    .customerId(customerId)
                    .artistId(artistId)
                    .title("作品价格调整通知")
                    .messageType("PORTFOLIO_PRICE_CHANGE")
                    .build();
            
            messageProducer.sendNotificationMessage(message);
            
            log.info("已向客户{}发送作品价格调整通知", customerId);
        }
    }
}
