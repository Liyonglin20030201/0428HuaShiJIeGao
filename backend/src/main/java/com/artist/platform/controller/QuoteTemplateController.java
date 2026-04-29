package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.QuoteTemplateDTO;
import com.artist.platform.entity.QuoteTemplate;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.QuoteTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quote-template")
@PreAuthorize("hasRole('ARTIST')")
public class QuoteTemplateController {
    
    @Autowired
    private QuoteTemplateService quoteTemplateService;
    
    @GetMapping("/list")
    public Result<List<QuoteTemplateDTO>> getMyTemplates(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<QuoteTemplateDTO> templates = quoteTemplateService.getArtistTemplates(userDetails.getId());
        return Result.success(templates);
    }
    
    @GetMapping("/{id}")
    public Result<QuoteTemplate> getTemplate(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        QuoteTemplate template = quoteTemplateService.getTemplateById(id, userDetails.getId());
        return Result.success(template);
    }
    
    @PostMapping
    public Result<QuoteTemplate> createTemplate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody QuoteTemplateDTO templateDTO) {
        QuoteTemplate template = quoteTemplateService.createTemplate(userDetails.getId(), templateDTO);
        return Result.success(template);
    }
    
    @PutMapping("/{id}")
    public Result<QuoteTemplate> updateTemplate(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody QuoteTemplateDTO templateDTO) {
        QuoteTemplate template = quoteTemplateService.updateTemplate(id, userDetails.getId(), templateDTO);
        return Result.success(template);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteTemplate(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean deleted = quoteTemplateService.deleteTemplate(id, userDetails.getId());
        if (deleted) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
    
    @PutMapping("/{id}/set-default")
    public Result<Void> setDefaultTemplate(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean success = quoteTemplateService.setDefaultTemplate(id, userDetails.getId());
        if (success) {
            return Result.success();
        }
        return Result.error("设置默认模板失败");
    }
}
