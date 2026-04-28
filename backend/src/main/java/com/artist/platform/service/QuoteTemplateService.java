package com.artist.platform.service;

import com.artist.platform.dto.QuoteTemplateDTO;
import com.artist.platform.entity.QuoteTemplate;

import java.util.List;

public interface QuoteTemplateService {
    
    QuoteTemplate createTemplate(Long artistId, QuoteTemplateDTO templateDTO);
    
    QuoteTemplate updateTemplate(Long templateId, Long artistId, QuoteTemplateDTO templateDTO);
    
    boolean deleteTemplate(Long templateId, Long artistId);
    
    QuoteTemplate getTemplateById(Long templateId, Long artistId);
    
    List<QuoteTemplateDTO> getArtistTemplates(Long artistId);
    
    boolean setDefaultTemplate(Long templateId, Long artistId);
}
