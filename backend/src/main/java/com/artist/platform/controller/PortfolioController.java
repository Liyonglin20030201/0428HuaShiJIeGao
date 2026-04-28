package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.PortfolioDTO;
import com.artist.platform.entity.Portfolio;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.PortfolioService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {
    
    @Autowired
    private PortfolioService portfolioService;
    
    @GetMapping("/public/list")
    public Result<Page<PortfolioDTO>> getPublicPortfolios(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag) {
        Page<PortfolioDTO> portfolios = portfolioService.getPublicPortfolios(page, size, keyword, tag);
        return Result.success(portfolios, portfolios.getTotal());
    }
    
    @GetMapping("/public/{id}")
    public Result<PortfolioDTO> getPublicPortfolio(@PathVariable Long id) {
        PortfolioDTO portfolio = portfolioService.getPortfolioById(id);
        portfolioService.increaseViewCount(id);
        return Result.success(portfolio);
    }
    
    @GetMapping("/artist/{artistId}")
    public Result<Page<PortfolioDTO>> getArtistPortfolios(
            @PathVariable Long artistId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        Page<PortfolioDTO> portfolios = portfolioService.getArtistPortfolios(artistId, page, size);
        return Result.success(portfolios, portfolios.getTotal());
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Portfolio> createPortfolio(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody PortfolioDTO portfolioDTO) {
        Portfolio portfolio = portfolioService.createPortfolio(userDetails.getId(), portfolioDTO);
        return Result.success(portfolio);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Portfolio> updatePortfolio(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody PortfolioDTO portfolioDTO) {
        Portfolio portfolio = portfolioService.updatePortfolio(id, userDetails.getId(), portfolioDTO);
        return Result.success(portfolio);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Void> deletePortfolio(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean deleted = portfolioService.deletePortfolio(id, userDetails.getId());
        if (deleted) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Page<PortfolioDTO>> getMyPortfolios(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        Page<PortfolioDTO> portfolios = portfolioService.getArtistPortfolios(userDetails.getId(), page, size);
        return Result.success(portfolios, portfolios.getTotal());
    }
    
    @GetMapping("/{id}")
    public Result<PortfolioDTO> getPortfolio(@PathVariable Long id) {
        PortfolioDTO portfolio = portfolioService.getPortfolioById(id);
        return Result.success(portfolio);
    }
}
