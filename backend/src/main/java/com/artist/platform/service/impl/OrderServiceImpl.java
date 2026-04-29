package com.artist.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.artist.platform.common.enums.OrderStatusEnum;
import com.artist.platform.common.enums.QuoteStatusEnum;
import com.artist.platform.dto.OrderDTO;
import com.artist.platform.dto.SubmissionDTO;
import com.artist.platform.entity.*;
import com.artist.platform.mapper.*;
import com.artist.platform.mq.MessageProducer;
import com.artist.platform.mq.OrderMessage;
import com.artist.platform.service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrdersMapper ordersMapper;
    
    @Autowired
    private QuoteMapper quoteMapper;
    
    @Autowired
    private RequirementMapper requirementMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private SubmissionMapper submissionMapper;
    
    @Autowired
    private MessageProducer messageProducer;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Orders createOrderFromQuote(Long quoteId, Long customerId) {
        Quote quote = quoteMapper.selectById(quoteId);
        if (quote == null) {
            throw new IllegalArgumentException("报价不存在");
        }
        if (!QuoteStatusEnum.ACCEPTED.getCode().equals(quote.getStatus())) {
            throw new IllegalArgumentException("报价未中标，无法创建订单");
        }
        
        Requirement requirement = requirementMapper.selectById(quote.getRequirementId());
        if (requirement == null) {
            throw new IllegalArgumentException("需求不存在");
        }
        
        Orders existing = ordersMapper.selectOne(
                new LambdaQueryWrapper<Orders>()
                        .eq(Orders::getQuoteId, quoteId)
                        .eq(Orders::getDeleted, 0)
        );
        if (existing != null) {
            return existing;
        }
        
        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        order.setRequirementId(quote.getRequirementId());
        order.setQuoteId(quoteId);
        order.setCustomerId(customerId);
        order.setArtistId(quote.getArtistId());
        order.setTitle(requirement.getTitle());
        order.setDescription(requirement.getDescription());
        order.setTotalAmount(quote.getPrice());
        order.setDepositAmount(quote.getPrice().multiply(quote.getDepositRatio()));
        order.setBalanceAmount(quote.getPrice().subtract(quote.getPrice().multiply(quote.getDepositRatio())));
        order.setDeliveryDays(quote.getDeliveryDays());
        order.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
        
        ordersMapper.insert(order);
        
        log.info("订单创建成功，订单号：{}，金额：{}", order.getOrderNo(), order.getTotalAmount());
        
        return order;
    }
    
    @Override
    public OrderDTO getOrderById(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        return convertToDTO(order);
    }
    
    @Override
    public Page<OrderDTO> getCustomerOrders(Long customerId, int page, int size, Integer status) {
        Page<Orders> orderPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getCustomerId, customerId);
        wrapper.eq(Orders::getDeleted, 0);
        
        if (status != null) {
            wrapper.eq(Orders::getStatus, status);
        }
        
        wrapper.orderByDesc(Orders::getCreateTime);
        
        ordersMapper.selectPage(orderPage, wrapper);
        
        Page<OrderDTO> dtoPage = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        dtoPage.setRecords(orderPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public Page<OrderDTO> getArtistOrders(Long artistId, int page, int size, Integer status) {
        Page<Orders> orderPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getArtistId, artistId);
        wrapper.eq(Orders::getDeleted, 0);
        
        if (status != null) {
            wrapper.eq(Orders::getStatus, status);
        }
        
        wrapper.orderByDesc(Orders::getCreateTime);
        
        ordersMapper.selectPage(orderPage, wrapper);
        
        Page<OrderDTO> dtoPage = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        dtoPage.setRecords(orderPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startWork(Long orderId, Long artistId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (!OrderStatusEnum.DEPOSIT_PAID.getCode().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许开始创作");
        }
        
        Integer oldStatus = order.getStatus();
        order.setStatus(OrderStatusEnum.IN_PROGRESS.getCode());
        ordersMapper.updateById(order);
        
        sendStatusMessage(order, oldStatus, OrderStatusEnum.IN_PROGRESS.getCode());
        
        log.info("画师{}开始订单{}的创作", artistId, orderId);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitWork(Long orderId, Long artistId, String description, String previewImages, String sourceFiles) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getArtistId().equals(artistId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (!OrderStatusEnum.IN_PROGRESS.getCode().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许提交稿件");
        }
        
        Integer maxVersion = submissionMapper.selectCount(
                new LambdaQueryWrapper<Submission>()
                        .eq(Submission::getOrderId, orderId)
        ).intValue();
        
        Submission submission = new Submission();
        submission.setOrderId(orderId);
        submission.setArtistId(artistId);
        submission.setVersion(maxVersion + 1);
        submission.setDescription(description);
        submission.setPreviewImages(previewImages);
        submission.setSourceFiles(sourceFiles);
        submission.setIsAccepted(0);
        
        submissionMapper.insert(submission);
        
        Integer oldStatus = order.getStatus();
        order.setStatus(OrderStatusEnum.SUBMITTED.getCode());
        ordersMapper.updateById(order);
        
        sendStatusMessage(order, oldStatus, OrderStatusEnum.SUBMITTED.getCode());
        
        log.info("画师{}提交订单{}的稿件，版本：{}", artistId, orderId, submission.getVersion());
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean acceptOrder(Long orderId, Long customerId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (!OrderStatusEnum.SUBMITTED.getCode().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许验收");
        }
        
        Submission submission = submissionMapper.selectOne(
                new LambdaQueryWrapper<Submission>()
                        .eq(Submission::getOrderId, orderId)
                        .orderByDesc(Submission::getCreateTime)
                        .last("LIMIT 1")
        );
        
        if (submission != null) {
            submission.setIsAccepted(1);
            submissionMapper.updateById(submission);
        }
        
        Integer oldStatus = order.getStatus();
        order.setStatus(OrderStatusEnum.ACCEPTED.getCode());
        ordersMapper.updateById(order);
        
        sendStatusMessage(order, oldStatus, OrderStatusEnum.ACCEPTED.getCode());
        
        log.info("客户{}验收订单{}成功", customerId, orderId);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId, String reason) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!order.getCustomerId().equals(userId) && !order.getArtistId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        
        if (OrderStatusEnum.COMPLETED.getCode().equals(order.getStatus())
                || OrderStatusEnum.CANCELLED.getCode().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许取消");
        }
        
        Integer oldStatus = order.getStatus();
        order.setStatus(OrderStatusEnum.CANCELLED.getCode());
        ordersMapper.updateById(order);
        
        sendStatusMessage(order, oldStatus, OrderStatusEnum.CANCELLED.getCode());
        
        log.info("用户{}取消订单{}，原因：{}", userId, orderId, reason);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long orderId, Integer status) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        Integer oldStatus = order.getStatus();
        order.setStatus(status);
        ordersMapper.updateById(order);
        
        sendStatusMessage(order, oldStatus, status);
        
        log.info("订单{}状态变更：{} -> {}", orderId, oldStatus, status);
        return true;
    }
    
    private String generateOrderNo() {
        return "ORD" + IdUtil.getSnowflakeNextIdStr();
    }
    
    private void sendStatusMessage(Orders order, Integer oldStatus, Integer newStatus) {
        OrderMessage message = OrderMessage.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .customerId(order.getCustomerId())
                .artistId(order.getArtistId())
                .title(order.getTitle())
                .messageType("ORDER_STATUS")
                .build();
        
        messageProducer.sendOrderStatusMessage(message);
    }
    
    private OrderDTO convertToDTO(Orders order) {
        OrderDTO dto = new OrderDTO();
        BeanUtils.copyProperties(order, dto);
        
        User customer = userMapper.selectById(order.getCustomerId());
        if (customer != null) {
            dto.setCustomerName(customer.getNickname() != null ? customer.getNickname() : customer.getUsername());
            dto.setCustomerAvatar(customer.getAvatar());
        }
        
        User artist = userMapper.selectById(order.getArtistId());
        if (artist != null) {
            dto.setArtistName(artist.getNickname() != null ? artist.getNickname() : artist.getUsername());
            dto.setArtistAvatar(artist.getAvatar());
        }
        
        return dto;
    }
}
