package com.artist.platform.service;

import com.artist.platform.dto.PortfolioDTO;
import com.artist.platform.entity.Portfolio;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

public interface PortfolioService {
    
    Portfolio createPortfolio(Long artistId, PortfolioDTO portfolioDTO);
    
    Portfolio updatePortfolio(Long portfolioId, Long artistId, PortfolioDTO portfolioDTO);
    
    boolean deletePortfolio(Long portfolioId, Long artistId);
    
    PortfolioDTO getPortfolioById(Long portfolioId);
    
    Page<PortfolioDTO> getPublicPortfolios(int page, int size, String keyword, String tag);
    
    Page<PortfolioDTO> getArtistPortfolios(Long artistId, int page, int size);
    
    boolean increaseViewCount(Long portfolioId);
}
