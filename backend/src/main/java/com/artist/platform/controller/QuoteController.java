package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.QuoteDTO;
import com.artist.platform.entity.Quote;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.QuoteService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quote")
public class QuoteController {
    
    @Autowired
    private QuoteService quoteService;
    
    @GetMapping("/requirement/{requirementId}")
    public Result<List<QuoteDTO>> getQuotesByRequirementId(@PathVariable Long requirementId) {
        List<QuoteDTO> quotes = quoteService.getQuotesByRequirementId(requirementId);
        return Result.success(quotes);
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Page<QuoteDTO>> getMyQuotes(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<QuoteDTO> quotes = quoteService.getArtistQuotes(userDetails.getId(), page, size);
        return Result.success(quotes, quotes.getTotal());
    }
    
    @PostMapping("/requirement/{requirementId}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Quote> createQuote(
            @PathVariable Long requirementId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody QuoteDTO quoteDTO) {
        Quote quote = quoteService.createQuote(userDetails.getId(), requirementId, quoteDTO);
        return Result.success(quote);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Quote> updateQuote(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody QuoteDTO quoteDTO) {
        Quote quote = quoteService.updateQuote(id, userDetails.getId(), quoteDTO);
        return Result.success(quote);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Void> deleteQuote(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean deleted = quoteService.deleteQuote(id, userDetails.getId());
        if (deleted) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
    
    @GetMapping("/{id}")
    public Result<QuoteDTO> getQuote(@PathVariable Long id) {
        QuoteDTO quote = quoteService.getQuoteById(id);
        return Result.success(quote);
    }
}
