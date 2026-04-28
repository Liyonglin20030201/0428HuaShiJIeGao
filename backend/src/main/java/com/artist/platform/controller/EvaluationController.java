package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.ReviewDTO;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.ReviewService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/review")
public class EvaluationController {
    
    @Autowired
    private ReviewService reviewService;
    
    @PostMapping("/order/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<ReviewDTO> createReview(
            @PathVariable Long orderId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody ReviewDTO reviewDTO) {
        ReviewDTO review = reviewService.createReview(orderId, userDetails.getId(), reviewDTO);
        return Result.success(review);
    }
    
    @GetMapping("/order/{orderId}")
    public Result<ReviewDTO> getReviewByOrderId(@PathVariable Long orderId) {
        ReviewDTO review = reviewService.getReviewByOrderId(orderId);
        return Result.success(review);
    }
    
    @GetMapping("/my")
    public Result<Page<ReviewDTO>> getMyReviews(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ReviewDTO> reviews;
        
        if ("ARTIST".equals(userDetails.getRole())) {
            reviews = reviewService.getArtistReviews(userDetails.getId(), page, size);
        } else {
            reviews = reviewService.getCustomerReviews(userDetails.getId(), page, size);
        }
        
        return Result.success(reviews, reviews.getTotal());
    }
    
    @GetMapping("/artist/{artistId}")
    public Result<Page<ReviewDTO>> getArtistReviews(
            @PathVariable Long artistId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ReviewDTO> reviews = reviewService.getArtistReviews(artistId, page, size);
        return Result.success(reviews, reviews.getTotal());
    }
    
    @GetMapping("/has-reviewed/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Map<String, Boolean>> hasReviewed(
            @PathVariable Long orderId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean hasReviewed = reviewService.hasReviewed(orderId, userDetails.getId());
        Map<String, Boolean> result = new HashMap<>();
        result.put("hasReviewed", hasReviewed);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<ReviewDTO> getReview(@PathVariable Long id) {
        ReviewDTO review = reviewService.getReviewById(id);
        return Result.success(review);
    }
}
