package com.artist.platform.service.impl;

import com.artist.platform.dto.QuoteTemplateDTO;
import com.artist.platform.entity.QuoteTemplate;
import com.artist.platform.mapper.QuoteTemplateMapper;
import com.artist.platform.service.QuoteTemplateService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class QuoteTemplateServiceImpl implements QuoteTemplateService {
    
    @Autowired
    private QuoteTemplateMapper quoteTemplateMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public QuoteTemplate createTemplate(Long artistId, QuoteTemplateDTO templateDTO) {
        QuoteTemplate template = new QuoteTemplate();
        template.setArtistId(artistId);
        template.setName(templateDTO.getName());
        template.setPrice(templateDTO.getPrice());
        template.setDeliveryDays(templateDTO.getDeliveryDays());
        template.setDescription(templateDTO.getDescription());
        template.setIsDefault(templateDTO.getIsDefault() != null ? templateDTO.getIsDefault() : 0);
        
        if (template.getIsDefault() == 1) {
            quoteTemplateMapper.update(null,
                    new LambdaUpdateWrapper<QuoteTemplate>()
                            .eq(QuoteTemplate::getArtistId, artistId)
                            .eq(QuoteTemplate::getIsDefault, 1)
                            .eq(QuoteTemplate::getDeleted, 0)
                            .set(QuoteTemplate::getIsDefault, 0)
            );
        }
        
        quoteTemplateMapper.insert(template);
        
        log.info("画师{}创建报价模板：{}", artistId, template.getName());
        return template;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public QuoteTemplate updateTemplate(Long templateId, Long artistId, QuoteTemplateDTO templateDTO) {
        QuoteTemplate template = quoteTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new IllegalArgumentException("模板不存在");
        }
        if (!template.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权修改此模板");
        }
        
        if (templateDTO.getName() != null) {
            template.setName(templateDTO.getName());
        }
        if (templateDTO.getPrice() != null) {
            template.setPrice(templateDTO.getPrice());
        }
        if (templateDTO.getDeliveryDays() != null) {
            template.setDeliveryDays(templateDTO.getDeliveryDays());
        }
        if (templateDTO.getDescription() != null) {
            template.setDescription(templateDTO.getDescription());
        }
        
        if (templateDTO.getIsDefault() != null && templateDTO.getIsDefault() == 1 && template.getIsDefault() != 1) {
            quoteTemplateMapper.update(null,
                    new LambdaUpdateWrapper<QuoteTemplate>()
                            .eq(QuoteTemplate::getArtistId, artistId)
                            .eq(QuoteTemplate::getIsDefault, 1)
                            .eq(QuoteTemplate::getDeleted, 0)
                            .set(QuoteTemplate::getIsDefault, 0)
            );
            template.setIsDefault(1);
        } else if (templateDTO.getIsDefault() != null && templateDTO.getIsDefault() == 0) {
            template.setIsDefault(0);
        }
        
        quoteTemplateMapper.updateById(template);
        
        log.info("画师{}更新报价模板：{}", artistId, templateId);
        return template;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTemplate(Long templateId, Long artistId) {
        QuoteTemplate template = quoteTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new IllegalArgumentException("模板不存在");
        }
        if (!template.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权删除此模板");
        }
        
        return quoteTemplateMapper.deleteById(templateId) > 0;
    }
    
    @Override
    public QuoteTemplate getTemplateById(Long templateId, Long artistId) {
        QuoteTemplate template = quoteTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new IllegalArgumentException("模板不存在");
        }
        if (!template.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权查看此模板");
        }
        return template;
    }
    
    @Override
    public List<QuoteTemplateDTO> getArtistTemplates(Long artistId) {
        List<QuoteTemplate> templates = quoteTemplateMapper.selectList(
                new LambdaQueryWrapper<QuoteTemplate>()
                        .eq(QuoteTemplate::getArtistId, artistId)
                        .eq(QuoteTemplate::getDeleted, 0)
                        .orderByDesc(QuoteTemplate::getIsDefault)
                        .orderByDesc(QuoteTemplate::getCreateTime)
        );
        
        return templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefaultTemplate(Long templateId, Long artistId) {
        QuoteTemplate template = quoteTemplateMapper.selectById(templateId);
        if (template == null) {
            throw new IllegalArgumentException("模板不存在");
        }
        if (!template.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权操作此模板");
        }
        
        quoteTemplateMapper.update(null,
                new LambdaUpdateWrapper<QuoteTemplate>()
                        .eq(QuoteTemplate::getArtistId, artistId)
                        .eq(QuoteTemplate::getIsDefault, 1)
                        .eq(QuoteTemplate::getDeleted, 0)
                        .set(QuoteTemplate::getIsDefault, 0)
        );
        
        template.setIsDefault(1);
        return quoteTemplateMapper.updateById(template) > 0;
    }
    
    private QuoteTemplateDTO convertToDTO(QuoteTemplate template) {
        QuoteTemplateDTO dto = new QuoteTemplateDTO();
        BeanUtils.copyProperties(template, dto);
        return dto;
    }
}
