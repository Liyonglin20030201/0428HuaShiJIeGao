package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.entity.ArtistFavoriteRequirement;
import com.artist.platform.entity.CustomerFavoriteArtist;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.FavoriteService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @PostMapping("/requirement/{requirementId}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Map<String, Object>> toggleFavoriteRequirement(
            @PathVariable Long requirementId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean isFavorite = favoriteService.toggleFavoriteRequirement(userDetails.getId(), requirementId);
        Map<String, Object> result = new HashMap<>();
        result.put("isFavorite", isFavorite);
        return Result.success(result);
    }
    
    @PostMapping("/artist/{artistId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Map<String, Object>> toggleFavoriteArtist(
            @PathVariable Long artistId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean isFavorite = favoriteService.toggleFavoriteArtist(userDetails.getId(), artistId);
        Map<String, Object> result = new HashMap<>();
        result.put("isFavorite", isFavorite);
        return Result.success(result);
    }
    
    @GetMapping("/requirement/{requirementId}/status")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Map<String, Object>> checkFavoriteRequirement(
            @PathVariable Long requirementId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean isFavorite = favoriteService.isFavoriteRequirement(userDetails.getId(), requirementId);
        Map<String, Object> result = new HashMap<>();
        result.put("isFavorite", isFavorite);
        return Result.success(result);
    }
    
    @GetMapping("/artist/{artistId}/status")
    public Result<Map<String, Object>> checkFavoriteArtist(
            @PathVariable Long artistId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean isFavorite = userDetails != null && 
                favoriteService.isFavoriteArtist(userDetails.getId(), artistId);
        Map<String, Object> result = new HashMap<>();
        result.put("isFavorite", isFavorite);
        return Result.success(result);
    }
    
    @GetMapping("/my/requirements")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Page<ArtistFavoriteRequirement>> getMyFavoriteRequirements(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ArtistFavoriteRequirement> favorites = favoriteService.getArtistFavorites(userDetails.getId(), page, size);
        return Result.success(favorites, favorites.getTotal());
    }
    
    @GetMapping("/my/artists")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Page<CustomerFavoriteArtist>> getMyFavoriteArtists(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<CustomerFavoriteArtist> favorites = favoriteService.getCustomerFavorites(userDetails.getId(), page, size);
        return Result.success(favorites, favorites.getTotal());
    }
    
    @GetMapping("/artist/{artistId}/count")
    public Result<Map<String, Long>> getFavoriteArtistCount(@PathVariable Long artistId) {
        long count = favoriteService.getFavoriteArtistCount(artistId);
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
}
