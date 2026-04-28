package com.artist.platform.service.impl;

import cn.hutool.json.JSONUtil;
import com.artist.platform.common.enums.OrderStatusEnum;
import com.artist.platform.dto.ReviewDTO;
import com.artist.platform.entity.*;
import com.artist.platform.mapper.*;
import com.artist.platform.service.OrderService;
import com.artist.platform.service.ReviewService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {
    
    @Autowired
    private ReviewMapper reviewMapper;
    
    @Autowired
    private OrdersMapper ordersMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ArtistProfileMapper artistProfileMapper;
    
    @Autowired
    private CreditRecordMapper creditRecordMapper;
    
    @Autowired
    private OrderService orderService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReviewDTO createReview(Long orderId, Long customerId, ReviewDTO reviewDTO) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("无权评价此订单");
        }
        if (!OrderStatusEnum.ACCEPTED.getCode().equals(order.getStatus())
                && !OrderStatusEnum.COMPLETED.getCode().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许评价，请先验收稿件");
        }
        
        Review existing = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, orderId)
                        .eq(Review::getDeleted, 0)
        );
        
        if (existing != null) {
            throw new IllegalArgumentException("订单已评价，无法重复评价");
        }
        
        Review review = new Review();
        review.setOrderId(orderId);
        review.setCustomerId(customerId);
        review.setArtistId(order.getArtistId());
        review.setRating(reviewDTO.getRating() != null ? reviewDTO.getRating() : 5);
        review.setContent(reviewDTO.getContent());
        
        if (reviewDTO.getImages() != null && !reviewDTO.getImages().isEmpty()) {
            review.setImages(JSONUtil.toJsonStr(reviewDTO.getImages()));
        }
        
        review.setIsAnonymous(reviewDTO.getIsAnonymous() != null ? reviewDTO.getIsAnonymous() : 0);
        
        reviewMapper.insert(review);
        
        updateArtistRating(order.getArtistId(), reviewDTO.getRating());
        
        updateCreditScore(customerId, 5, "ORDER_REVIEW", orderId, "完成订单评价，信用积分+5");
        
        int rating = reviewDTO.getRating() != null ? reviewDTO.getRating() : 5;
        if (rating >= 4) {
            updateCreditScore(order.getArtistId(), 3, "GOOD_REVIEW", orderId, "获得好评，信用积分+3");
        } else if (rating <= 2) {
            updateCreditScore(order.getArtistId(), -5, "BAD_REVIEW", orderId, "获得差评，信用积分-5");
        }
        
        log.info("客户{}对订单{}评价完成，评分：{}", customerId, orderId, reviewDTO.getRating());
        
        return convertToDTO(review);
    }
    
    @Override
    public ReviewDTO getReviewById(Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw new IllegalArgumentException("评价不存在");
        }
        return convertToDTO(review);
    }
    
    @Override
    public ReviewDTO getReviewByOrderId(Long orderId) {
        Review review = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, orderId)
                        .eq(Review::getDeleted, 0)
        );
        return review != null ? convertToDTO(review) : null;
    }
    
    @Override
    public Page<ReviewDTO> getArtistReviews(Long artistId, int page, int size) {
        Page<Review> reviewPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getArtistId, artistId);
        wrapper.eq(Review::getDeleted, 0);
        wrapper.orderByDesc(Review::getCreateTime);
        
        reviewMapper.selectPage(reviewPage, wrapper);
        
        Page<ReviewDTO> dtoPage = new Page<>(reviewPage.getCurrent(), reviewPage.getSize(), reviewPage.getTotal());
        dtoPage.setRecords(reviewPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public Page<ReviewDTO> getCustomerReviews(Long customerId, int page, int size) {
        Page<Review> reviewPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getCustomerId, customerId);
        wrapper.eq(Review::getDeleted, 0);
        wrapper.orderByDesc(Review::getCreateTime);
        
        reviewMapper.selectPage(reviewPage, wrapper);
        
        Page<ReviewDTO> dtoPage = new Page<>(reviewPage.getCurrent(), reviewPage.getSize(), reviewPage.getTotal());
        dtoPage.setRecords(reviewPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public boolean hasReviewed(Long orderId, Long customerId) {
        return reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, orderId)
                        .eq(Review::getCustomerId, customerId)
                        .eq(Review::getDeleted, 0)
        ) > 0;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void updateArtistRating(Long artistId, Integer newRating) {
        ArtistProfile profile = artistProfileMapper.selectOne(
                new LambdaQueryWrapper<ArtistProfile>().eq(ArtistProfile::getUserId, artistId)
        );
        
        if (profile == null) {
            profile = new ArtistProfile();
            profile.setUserId(artistId);
            profile.setCompleteOrders(1);
            profile.setAvgRating(BigDecimal.valueOf(newRating));
            artistProfileMapper.insert(profile);
            return;
        }
        
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getArtistId, artistId)
                        .eq(Review::getDeleted, 0)
        );
        
        if (reviews.isEmpty()) {
            profile.setAvgRating(BigDecimal.valueOf(newRating));
            profile.setCompleteOrders(1);
        } else {
            int totalRatings = reviews.stream().mapToInt(Review::getRating).sum() + newRating;
            int count = reviews.size() + 1;
            BigDecimal avgRating = BigDecimal.valueOf(totalRatings)
                    .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
            
            profile.setAvgRating(avgRating);
            profile.setCompleteOrders(count);
        }
        
        artistProfileMapper.updateById(profile);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void updateCreditScore(Long userId, int amount, String type, Long relatedId, String description) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        
        int newScore = user.getCreditScore() + amount;
        if (newScore < 0) {
            newScore = 0;
        }
        if (newScore > 100) {
            newScore = 100;
        }
        
        user.setCreditScore(newScore);
        userMapper.updateById(user);
        
        CreditRecord creditRecord = new CreditRecord();
        creditRecord.setUserId(userId);
        creditRecord.setAmount(amount);
        creditRecord.setType(type);
        creditRecord.setRelatedId(relatedId);
        creditRecord.setDescription(description);
        
        creditRecordMapper.insert(creditRecord);
        
        log.info("用户{}信用积分变动：{}，当前积分：{}", userId, amount, newScore);
    }
    
    private ReviewDTO convertToDTO(Review review) {
        ReviewDTO dto = new ReviewDTO();
        BeanUtils.copyProperties(review, dto);
        
        if (review.getImages() != null) {
            dto.setImages(JSONUtil.parseArray(review.getImages()).toList(String.class));
        }
        
        if (review.getIsAnonymous() == null || review.getIsAnonymous() == 0) {
            User customer = userMapper.selectById(review.getCustomerId());
            if (customer != null) {
                dto.setCustomerName(customer.getNickname() != null ? customer.getNickname() : customer.getUsername());
                dto.setCustomerAvatar(customer.getAvatar());
            }
        } else {
            dto.setCustomerName("匿名用户");
        }
        
        User artist = userMapper.selectById(review.getArtistId());
        if (artist != null) {
            dto.setArtistName(artist.getNickname() != null ? artist.getNickname() : artist.getUsername());
            dto.setArtistAvatar(artist.getAvatar());
        }
        
        return dto;
    }
}
