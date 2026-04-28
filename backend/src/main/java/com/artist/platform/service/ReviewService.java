package com.artist.platform.service;

import com.artist.platform.dto.ReviewDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface ReviewService {
    
    ReviewDTO createReview(Long orderId, Long customerId, ReviewDTO reviewDTO);
    
    ReviewDTO getReviewById(Long reviewId);
    
    ReviewDTO getReviewByOrderId(Long orderId);
    
    Page<ReviewDTO> getArtistReviews(Long artistId, int page, int size);
    
    Page<ReviewDTO> getCustomerReviews(Long customerId, int page, int size);
    
    boolean hasReviewed(Long orderId, Long customerId);
}
