package com.artist.platform.service;

import com.artist.platform.dto.QuoteDTO;
import com.artist.platform.entity.Quote;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

public interface QuoteService {
    
    Quote createQuote(Long artistId, Long requirementId, QuoteDTO quoteDTO);
    
    Quote updateQuote(Long quoteId, Long artistId, QuoteDTO quoteDTO);
    
    boolean deleteQuote(Long quoteId, Long artistId);
    
    QuoteDTO getQuoteById(Long quoteId);
    
    List<QuoteDTO> getQuotesByRequirementId(Long requirementId);
    
    Page<QuoteDTO> getArtistQuotes(Long artistId, int page, int size);
    
    Quote getAcceptedQuoteByRequirementId(Long requirementId);
}
