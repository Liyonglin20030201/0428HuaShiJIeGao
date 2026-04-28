package com.artist.platform.service.impl;

import cn.hutool.json.JSONUtil;
import com.artist.platform.common.enums.QuoteStatusEnum;
import com.artist.platform.dto.QuoteDTO;
import com.artist.platform.entity.Quote;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.QuoteMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.service.QuoteService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class QuoteServiceImpl implements QuoteService {
    
    @Autowired
    private QuoteMapper quoteMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Override
    public Quote createQuote(Long artistId, Long requirementId, QuoteDTO quoteDTO) {
        Quote existing = quoteMapper.selectOne(
                new LambdaQueryWrapper<Quote>()
                        .eq(Quote::getRequirementId, requirementId)
                        .eq(Quote::getArtistId, artistId)
                        .eq(Quote::getDeleted, 0)
        );
        
        if (existing != null) {
            throw new IllegalArgumentException("您已对该需求提交过报价");
        }
        
        Quote quote = new Quote();
        quote.setRequirementId(requirementId);
        quote.setArtistId(artistId);
        quote.setPrice(quoteDTO.getPrice());
        quote.setDepositRatio(quoteDTO.getDepositRatio() != null ? quoteDTO.getDepositRatio() : new java.math.BigDecimal("0.50"));
        quote.setDeliveryDays(quoteDTO.getDeliveryDays());
        quote.setDescription(quoteDTO.getDescription());
        quote.setStatus(QuoteStatusEnum.PENDING.getCode());
        
        quoteMapper.insert(quote);
        log.info("画师{}对需求{}提交报价成功，报价金额：{}", artistId, requirementId, quote.getPrice());
        
        return quote;
    }
    
    @Override
    public Quote updateQuote(Long quoteId, Long artistId, QuoteDTO quoteDTO) {
        Quote quote = quoteMapper.selectById(quoteId);
        if (quote == null) {
            throw new IllegalArgumentException("报价不存在");
        }
        if (!quote.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权修改此报价");
        }
        if (!QuoteStatusEnum.PENDING.getCode().equals(quote.getStatus())) {
            throw new IllegalArgumentException("报价已审核，无法修改");
        }
        
        if (quoteDTO.getPrice() != null) {
            quote.setPrice(quoteDTO.getPrice());
        }
        if (quoteDTO.getDepositRatio() != null) {
            quote.setDepositRatio(quoteDTO.getDepositRatio());
        }
        if (quoteDTO.getDeliveryDays() != null) {
            quote.setDeliveryDays(quoteDTO.getDeliveryDays());
        }
        if (quoteDTO.getDescription() != null) {
            quote.setDescription(quoteDTO.getDescription());
        }
        
        quoteMapper.updateById(quote);
        return quote;
    }
    
    @Override
    public boolean deleteQuote(Long quoteId, Long artistId) {
        Quote quote = quoteMapper.selectById(quoteId);
        if (quote == null) {
            throw new IllegalArgumentException("报价不存在");
        }
        if (!quote.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权删除此报价");
        }
        if (!QuoteStatusEnum.PENDING.getCode().equals(quote.getStatus())) {
            throw new IllegalArgumentException("报价已审核，无法删除");
        }
        
        return quoteMapper.deleteById(quoteId) > 0;
    }
    
    @Override
    public QuoteDTO getQuoteById(Long quoteId) {
        Quote quote = quoteMapper.selectById(quoteId);
        if (quote == null) {
            throw new IllegalArgumentException("报价不存在");
        }
        return convertToDTO(quote);
    }
    
    @Override
    public List<QuoteDTO> getQuotesByRequirementId(Long requirementId) {
        List<Quote> quotes = quoteMapper.selectList(
                new LambdaQueryWrapper<Quote>()
                        .eq(Quote::getRequirementId, requirementId)
                        .eq(Quote::getDeleted, 0)
                        .orderByDesc(Quote::getCreateTime)
        );
        
        return quotes.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public Page<QuoteDTO> getArtistQuotes(Long artistId, int page, int size) {
        Page<Quote> quotePage = new Page<>(page, size);
        
        LambdaQueryWrapper<Quote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Quote::getArtistId, artistId);
        wrapper.eq(Quote::getDeleted, 0);
        wrapper.orderByDesc(Quote::getCreateTime);
        
        quoteMapper.selectPage(quotePage, wrapper);
        
        Page<QuoteDTO> dtoPage = new Page<>(quotePage.getCurrent(), quotePage.getSize(), quotePage.getTotal());
        dtoPage.setRecords(quotePage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public Quote getAcceptedQuoteByRequirementId(Long requirementId) {
        return quoteMapper.selectOne(
                new LambdaQueryWrapper<Quote>()
                        .eq(Quote::getRequirementId, requirementId)
                        .eq(Quote::getStatus, QuoteStatusEnum.ACCEPTED.getCode())
                        .eq(Quote::getDeleted, 0)
        );
    }
    
    private QuoteDTO convertToDTO(Quote quote) {
        QuoteDTO dto = new QuoteDTO();
        BeanUtils.copyProperties(quote, dto);
        
        User artist = userMapper.selectById(quote.getArtistId());
        if (artist != null) {
            dto.setArtistName(artist.getNickname() != null ? artist.getNickname() : artist.getUsername());
            dto.setArtistAvatar(artist.getAvatar());
        }
        
        return dto;
    }
}
