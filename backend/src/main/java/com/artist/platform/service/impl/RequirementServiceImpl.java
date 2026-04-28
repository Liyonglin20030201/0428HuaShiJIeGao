package com.artist.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.artist.platform.common.enums.OrderStatusEnum;
import com.artist.platform.common.enums.QuoteStatusEnum;
import com.artist.platform.dto.RequirementDTO;
import com.artist.platform.entity.*;
import com.artist.platform.mapper.*;
import com.artist.platform.mq.MessageProducer;
import com.artist.platform.mq.OrderMessage;
import com.artist.platform.service.OrderService;
import com.artist.platform.service.QuoteService;
import com.artist.platform.service.RequirementService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RequirementServiceImpl implements RequirementService {
    
    @Autowired
    private RequirementMapper requirementMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private QuoteMapper quoteMapper;
    
    @Autowired
    private QuoteService quoteService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private MessageProducer messageProducer;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Requirement createRequirement(Long customerId, RequirementDTO requirementDTO) {
        Requirement requirement = new Requirement();
        requirement.setCustomerId(customerId);
        requirement.setTitle(requirementDTO.getTitle());
        requirement.setDescription(requirementDTO.getDescription());
        requirement.setCategory(requirementDTO.getCategory());
        requirement.setBudgetMin(requirementDTO.getBudgetMin());
        requirement.setBudgetMax(requirementDTO.getBudgetMax());
        requirement.setDeadline(requirementDTO.getDeadline() != null ? requirementDTO.getDeadline() : LocalDate.now().plusDays(30));
        
        if (requirementDTO.getReferenceImages() != null && !requirementDTO.getReferenceImages().isEmpty()) {
            requirement.setReferenceImages(JSONUtil.toJsonStr(requirementDTO.getReferenceImages()));
        }
        if (requirementDTO.getTags() != null && !requirementDTO.getTags().isEmpty()) {
            requirement.setTags(String.join(",", requirementDTO.getTags()));
        }
        
        requirement.setStatus(0);
        requirement.setIsPublic(requirementDTO.getIsPublic() != null ? requirementDTO.getIsPublic() : 1);
        
        requirementMapper.insert(requirement);
        log.info("客户{}创建需求成功，需求ID：{}", customerId, requirement.getId());
        
        return requirement;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Requirement updateRequirement(Long requirementId, Long customerId, RequirementDTO requirementDTO) {
        Requirement requirement = requirementMapper.selectById(requirementId);
        if (requirement == null) {
            throw new IllegalArgumentException("需求不存在");
        }
        if (!requirement.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("无权修改此需求");
        }
        
        if (requirementDTO.getTitle() != null) {
            requirement.setTitle(requirementDTO.getTitle());
        }
        if (requirementDTO.getDescription() != null) {
            requirement.setDescription(requirementDTO.getDescription());
        }
        if (requirementDTO.getCategory() != null) {
            requirement.setCategory(requirementDTO.getCategory());
        }
        if (requirementDTO.getBudgetMin() != null) {
            requirement.setBudgetMin(requirementDTO.getBudgetMin());
        }
        if (requirementDTO.getBudgetMax() != null) {
            requirement.setBudgetMax(requirementDTO.getBudgetMax());
        }
        if (requirementDTO.getDeadline() != null) {
            requirement.setDeadline(requirementDTO.getDeadline());
        }
        if (requirementDTO.getReferenceImages() != null) {
            requirement.setReferenceImages(JSONUtil.toJsonStr(requirementDTO.getReferenceImages()));
        }
        if (requirementDTO.getTags() != null) {
            requirement.setTags(String.join(",", requirementDTO.getTags()));
        }
        if (requirementDTO.getIsPublic() != null) {
            requirement.setIsPublic(requirementDTO.getIsPublic());
        }
        
        requirementMapper.updateById(requirement);
        return requirement;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRequirement(Long requirementId, Long customerId) {
        Requirement requirement = requirementMapper.selectById(requirementId);
        if (requirement == null) {
            throw new IllegalArgumentException("需求不存在");
        }
        if (!requirement.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("无权删除此需求");
        }
        
        return requirementMapper.deleteById(requirementId) > 0;
    }
    
    @Override
    public RequirementDTO getRequirementById(Long requirementId) {
        Requirement requirement = requirementMapper.selectById(requirementId);
        if (requirement == null) {
            throw new IllegalArgumentException("需求不存在");
        }
        return convertToDTO(requirement);
    }
    
    @Override
    public Page<RequirementDTO> getPublicRequirements(int page, int size, String keyword, String category) {
        Page<Requirement> requirementPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Requirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Requirement::getIsPublic, 1);
        wrapper.eq(Requirement::getDeleted, 0);
        wrapper.in(Requirement::getStatus, 0, 1);
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w
                    .like(Requirement::getTitle, keyword)
                    .or()
                    .like(Requirement::getDescription, keyword)
            );
        }
        
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Requirement::getCategory, category);
        }
        
        wrapper.orderByDesc(Requirement::getCreateTime);
        
        requirementMapper.selectPage(requirementPage, wrapper);
        
        Page<RequirementDTO> dtoPage = new Page<>(requirementPage.getCurrent(), requirementPage.getSize(), requirementPage.getTotal());
        dtoPage.setRecords(requirementPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public Page<RequirementDTO> getCustomerRequirements(Long customerId, int page, int size) {
        Page<Requirement> requirementPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Requirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Requirement::getCustomerId, customerId);
        wrapper.eq(Requirement::getDeleted, 0);
        wrapper.orderByDesc(Requirement::getCreateTime);
        
        requirementMapper.selectPage(requirementPage, wrapper);
        
        Page<RequirementDTO> dtoPage = new Page<>(requirementPage.getCurrent(), requirementPage.getSize(), requirementPage.getTotal());
        dtoPage.setRecords(requirementPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean selectQuote(Long requirementId, Long quoteId, Long customerId) {
        Requirement requirement = requirementMapper.selectById(requirementId);
        if (requirement == null) {
            throw new IllegalArgumentException("需求不存在");
        }
        if (!requirement.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("无权操作此需求");
        }
        if (requirement.getStatus() >= 2) {
            throw new IllegalArgumentException("需求已选择画师，无法重复选择");
        }
        
        Quote selectedQuote = quoteMapper.selectById(quoteId);
        if (selectedQuote == null) {
            throw new IllegalArgumentException("报价不存在");
        }
        if (!selectedQuote.getRequirementId().equals(requirementId)) {
            throw new IllegalArgumentException("报价不属于此需求");
        }
        if (!QuoteStatusEnum.PENDING.getCode().equals(selectedQuote.getStatus())) {
            throw new IllegalArgumentException("报价状态异常，无法选择");
        }
        
        quoteMapper.update(null,
                new LambdaUpdateWrapper<Quote>()
                        .eq(Quote::getRequirementId, requirementId)
                        .eq(Quote::getStatus, QuoteStatusEnum.PENDING.getCode())
                        .set(Quote::getStatus, QuoteStatusEnum.REJECTED.getCode())
        );
        
        selectedQuote.setStatus(QuoteStatusEnum.ACCEPTED.getCode());
        quoteMapper.updateById(selectedQuote);
        
        requirement.setStatus(2);
        requirementMapper.updateById(requirement);
        
        Orders order = orderService.createOrderFromQuote(quoteId, customerId);
        
        OrderMessage message = OrderMessage.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .oldStatus(0)
                .newStatus(OrderStatusEnum.PENDING_PAYMENT.getCode())
                .customerId(requirement.getCustomerId())
                .artistId(selectedQuote.getArtistId())
                .title(requirement.getTitle())
                .messageType("ORDER_STATUS")
                .build();
        
        messageProducer.sendOrderStatusMessage(message);
        
        log.info("客户{}选择报价{}，需求{}，订单{}创建成功", customerId, quoteId, requirementId, order.getId());
        
        return true;
    }
    
    private RequirementDTO convertToDTO(Requirement requirement) {
        RequirementDTO dto = new RequirementDTO();
        BeanUtils.copyProperties(requirement, dto);
        
        if (requirement.getReferenceImages() != null) {
            dto.setReferenceImages(JSONUtil.parseArray(requirement.getReferenceImages()).toList(String.class));
        }
        
        if (requirement.getTags() != null) {
            dto.setTags(Arrays.asList(requirement.getTags().split(",")));
        }
        
        User customer = userMapper.selectById(requirement.getCustomerId());
        if (customer != null) {
            dto.setCustomerName(customer.getNickname() != null ? customer.getNickname() : customer.getUsername());
            dto.setCustomerAvatar(customer.getAvatar());
        }
        
        return dto;
    }
}
