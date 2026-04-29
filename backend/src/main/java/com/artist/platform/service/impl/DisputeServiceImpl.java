package com.artist.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.artist.platform.entity.Blacklist;
import com.artist.platform.entity.CreditRecord;
import com.artist.platform.entity.Dispute;
import com.artist.platform.entity.DisputeEvidence;
import com.artist.platform.entity.Notification;
import com.artist.platform.entity.Orders;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.BlacklistMapper;
import com.artist.platform.mapper.CreditRecordMapper;
import com.artist.platform.mapper.DisputeEvidenceMapper;
import com.artist.platform.mapper.DisputeMapper;
import com.artist.platform.mapper.NotificationMapper;
import com.artist.platform.mapper.OrdersMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.mq.MessageProducer;
import com.artist.platform.mq.OrderMessage;
import com.artist.platform.service.DisputeService;
import com.artist.platform.service.PaymentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class DisputeServiceImpl implements DisputeService {
    
    @Autowired
    private DisputeMapper disputeMapper;
    
    @Autowired
    private DisputeEvidenceMapper disputeEvidenceMapper;
    
    @Autowired
    private BlacklistMapper blacklistMapper;
    
    @Autowired
    private OrdersMapper ordersMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private CreditRecordMapper creditRecordMapper;
    
    @Autowired
    private NotificationMapper notificationMapper;
    
    @Autowired
    private MessageProducer messageProducer;
    
    @Autowired
    private PaymentService paymentService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Dispute initiateDispute(Long initiatorId, String initiatorType, Long orderId,
                                     String title, String description, String disputeType,
                                     List<String> evidenceUrls) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        Long respondentId;
        if ("CUSTOMER".equals(initiatorType)) {
            if (!order.getCustomerId().equals(initiatorId)) {
                throw new IllegalArgumentException("无权申诉此订单");
            }
            respondentId = order.getArtistId();
        } else {
            if (!order.getArtistId().equals(initiatorId)) {
                throw new IllegalArgumentException("无权申诉此订单");
            }
            respondentId = order.getCustomerId();
        }
        
        Dispute existing = disputeMapper.selectOne(
                new LambdaQueryWrapper<Dispute>()
                        .eq(Dispute::getOrderId, orderId)
                        .eq(Dispute::getDeleted, 0)
                        .and(w -> w
                                .eq(Dispute::getStatus, "PENDING")
                                .or()
                                .eq(Dispute::getStatus, "PROCESSING")
                        )
        );
        
        if (existing != null) {
            throw new IllegalArgumentException("此订单已有未处理的纠纷申诉");
        }
        
        Dispute dispute = new Dispute();
        dispute.setDisputeNo("DIS" + IdUtil.getSnowflakeNextIdStr());
        dispute.setOrderId(orderId);
        dispute.setInitiatorId(initiatorId);
        dispute.setInitiatorType(initiatorType);
        dispute.setRespondentId(respondentId);
        dispute.setTitle(title);
        dispute.setDescription(description);
        dispute.setDisputeType(disputeType);
        dispute.setStatus("PENDING");
        dispute.setDeductCreditInitiator(0);
        dispute.setDeductCreditRespondent(0);
        dispute.setAddToBlacklistInitiator(0);
        dispute.setAddToBlacklistRespondent(0);
        
        if (evidenceUrls != null && !evidenceUrls.isEmpty()) {
            dispute.setEvidenceUrls(JSONUtil.toJsonStr(evidenceUrls));
        }
        
        disputeMapper.insert(dispute);
        
        sendDisputeNotification(dispute, "NEW_DISPUTE");
        
        log.info("发起纠纷申诉：纠纷编号={}, 发起人ID={}, 订单ID={}", dispute.getDisputeNo(), initiatorId, orderId);
        
        return dispute;
    }
    
    @Override
    public Dispute getDisputeById(Long disputeId, Long userId) {
        Dispute dispute = disputeMapper.selectById(disputeId);
        if (dispute == null) {
            return null;
        }
        
        if (!dispute.getInitiatorId().equals(userId) && !dispute.getRespondentId().equals(userId)) {
            User user = userMapper.selectById(userId);
            if (user == null || !"ADMIN".equals(user.getRole())) {
                throw new IllegalArgumentException("无权访问此纠纷");
            }
        }
        
        return dispute;
    }
    
    @Override
    public Page<Dispute> getUserDisputes(Long userId, int page, int size) {
        Page<Dispute> pageObj = new Page<>(page, size);
        
        return disputeMapper.selectPage(pageObj,
                new LambdaQueryWrapper<Dispute>()
                        .and(w -> w
                                .eq(Dispute::getInitiatorId, userId)
                                .or()
                                .eq(Dispute::getRespondentId, userId)
                        )
                        .eq(Dispute::getDeleted, 0)
                        .orderByDesc(Dispute::getCreateTime)
        );
    }
    
    @Override
    public Page<Dispute> getAdminDisputes(String status, int page, int size) {
        Page<Dispute> pageObj = new Page<>(page, size);
        
        LambdaQueryWrapper<Dispute> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dispute::getDeleted, 0);
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Dispute::getStatus, status);
        }
        
        wrapper.orderByDesc(Dispute::getCreateTime);
        
        return disputeMapper.selectPage(pageObj, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Dispute assignDispute(Long disputeId, Long adminId) {
        Dispute dispute = disputeMapper.selectById(disputeId);
        if (dispute == null) {
            throw new IllegalArgumentException("纠纷不存在");
        }
        
        dispute.setAssignedAdminId(adminId);
        dispute.setStatus("PROCESSING");
        
        disputeMapper.updateById(dispute);
        
        sendDisputeNotification(dispute, "DISPUTE_ASSIGNED");
        
        log.info("分配纠纷：纠纷ID={}, 管理员ID={}", disputeId, adminId);
        
        return dispute;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Dispute resolveDispute(Long disputeId, Long adminId, String processContent,
                                    String result, BigDecimal refundAmount,
                                    Integer deductCreditInitiator, Integer deductCreditRespondent,
                                    Integer addToBlacklistInitiator, Integer addToBlacklistRespondent,
                                    String blacklistReason) {
        Dispute dispute = disputeMapper.selectById(disputeId);
        if (dispute == null) {
            throw new IllegalArgumentException("纠纷不存在");
        }
        
        dispute.setProcessContent(processContent);
        dispute.setResult(result);
        dispute.setRefundAmount(refundAmount);
        dispute.setDeductCreditInitiator(deductCreditInitiator != null ? deductCreditInitiator : 0);
        dispute.setDeductCreditRespondent(deductCreditRespondent != null ? deductCreditRespondent : 0);
        dispute.setAddToBlacklistInitiator(addToBlacklistInitiator != null && addToBlacklistInitiator == 1 ? 1 : 0);
        dispute.setAddToBlacklistRespondent(addToBlacklistRespondent != null && addToBlacklistRespondent == 1 ? 1 : 0);
        dispute.setStatus("RESOLVED");
        dispute.setProcessTime(LocalDateTime.now());
        
        disputeMapper.updateById(dispute);
        
        if (deductCreditInitiator != null && deductCreditInitiator > 0) {
            updateCreditScore(dispute.getInitiatorId(), -deductCreditInitiator, 
                    "DISPUTE_PENALTY", disputeId, "纠纷仲裁处罚，信用积分-" + deductCreditInitiator);
        }
        
        if (deductCreditRespondent != null && deductCreditRespondent > 0) {
            updateCreditScore(dispute.getRespondentId(), -deductCreditRespondent,
                    "DISPUTE_PENALTY", disputeId, "纠纷仲裁处罚，信用积分-" + deductCreditRespondent);
        }
        
        if (addToBlacklistInitiator != null && addToBlacklistInitiator == 1) {
            addToBlacklist(dispute.getInitiatorId(), disputeId, adminId, 
                    blacklistReason != null ? blacklistReason : "纠纷仲裁处罚");
        }
        
        if (addToBlacklistRespondent != null && addToBlacklistRespondent == 1) {
            addToBlacklist(dispute.getRespondentId(), disputeId, adminId,
                    blacklistReason != null ? blacklistReason : "纠纷仲裁处罚");
        }
        
        if (refundAmount != null && refundAmount.compareTo(BigDecimal.ZERO) > 0) {
            Orders order = ordersMapper.selectById(dispute.getOrderId());
            if (order != null) {
                try {
                    if ("PARTIAL_REFUND".equals(result)) {
                        log.info("执行部分退款：订单ID={}, 金额={}", order.getId(), refundAmount);
                    }
                } catch (Exception e) {
                    log.error("退款处理失败", e);
                }
            }
        }
        
        sendDisputeNotification(dispute, "DISPUTE_RESOLVED");
        
        log.info("解决纠纷：纠纷ID={}, 结果={}", disputeId, result);
        
        return dispute;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DisputeEvidence addEvidence(Long disputeId, Long userId, String evidenceType,
                                         Long relatedId, String description, String fileUrl) {
        Dispute dispute = disputeMapper.selectById(disputeId);
        if (dispute == null) {
            throw new IllegalArgumentException("纠纷不存在");
        }
        
        if (!dispute.getInitiatorId().equals(userId) && !dispute.getRespondentId().equals(userId)) {
            throw new IllegalArgumentException("无权添加证据");
        }
        
        DisputeEvidence evidence = new DisputeEvidence();
        evidence.setDisputeId(disputeId);
        evidence.setEvidenceType(evidenceType);
        evidence.setRelatedId(relatedId);
        evidence.setDescription(description);
        evidence.setFileUrl(fileUrl);
        
        disputeEvidenceMapper.insert(evidence);
        
        log.info("添加纠纷证据：纠纷ID={}, 类型={}", disputeId, evidenceType);
        
        return evidence;
    }
    
    @Override
    public List<DisputeEvidence> getDisputeEvidences(Long disputeId) {
        return disputeEvidenceMapper.selectList(
                new LambdaQueryWrapper<DisputeEvidence>()
                        .eq(DisputeEvidence::getDisputeId, disputeId)
                        .eq(DisputeEvidence::getDeleted, 0)
                        .orderByDesc(DisputeEvidence::getCreateTime)
        );
    }
    
    @Override
    public boolean isUserBlacklisted(Long userId) {
        Blacklist blacklist = blacklistMapper.selectOne(
                new LambdaQueryWrapper<Blacklist>()
                        .eq(Blacklist::getUserId, userId)
                        .eq(Blacklist::getDeleted, 0)
                        .and(w -> w
                                .eq(Blacklist::getIsPermanent, 1)
                                .or()
                                .gt(Blacklist::getExpireTime, LocalDateTime.now())
                        )
        );
        
        return blacklist != null;
    }
    
    @Override
    public Blacklist getBlacklistRecord(Long userId) {
        return blacklistMapper.selectOne(
                new LambdaQueryWrapper<Blacklist>()
                        .eq(Blacklist::getUserId, userId)
                        .eq(Blacklist::getDeleted, 0)
        );
    }
    
    @Override
    public Page<Blacklist> getBlacklistRecords(int page, int size) {
        Page<Blacklist> pageObj = new Page<>(page, size);
        
        return blacklistMapper.selectPage(pageObj,
                new LambdaQueryWrapper<Blacklist>()
                        .eq(Blacklist::getDeleted, 0)
                        .orderByDesc(Blacklist::getCreateTime)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFromBlacklist(Long blacklistId, Long adminId) {
        Blacklist blacklist = blacklistMapper.selectById(blacklistId);
        if (blacklist == null) {
            return false;
        }
        
        return blacklistMapper.deleteById(blacklistId) > 0;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void updateCreditScore(Long userId, int amount, String type, Long relatedId, String description) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        
        int newScore = user.getCreditScore() + amount;
        if (newScore < 0) {
            newScore = 0;
        }
        if (newScore > 100) {
            newScore = 100;
        }
        
        user.setCreditScore(newScore);
        userMapper.updateById(user);
        
        CreditRecord creditRecord = new CreditRecord();
        creditRecord.setUserId(userId);
        creditRecord.setAmount(amount);
        creditRecord.setType(type);
        creditRecord.setRelatedId(relatedId);
        creditRecord.setDescription(description);
        
        creditRecordMapper.insert(creditRecord);
        
        log.info("用户{}信用积分变动：{}，当前积分：{}", userId, amount, newScore);
    }
    
    @Transactional(rollbackFor = Exception.class)
    public Blacklist addToBlacklist(Long userId, Long disputeId, Long adminId, String reason) {
        Blacklist existing = blacklistMapper.selectOne(
                new LambdaQueryWrapper<Blacklist>()
                        .eq(Blacklist::getUserId, userId)
                        .eq(Blacklist::getDeleted, 0)
        );
        
        if (existing != null) {
            return existing;
        }
        
        Blacklist blacklist = new Blacklist();
        blacklist.setUserId(userId);
        blacklist.setReason(reason);
        blacklist.setDisputeId(disputeId);
        blacklist.setAdminId(adminId);
        blacklist.setIsPermanent(1);
        
        blacklistMapper.insert(blacklist);
        
        log.info("将用户{}加入黑名单，原因：{}", userId, reason);
        
        return blacklist;
    }
    
    private void sendDisputeNotification(Dispute dispute, String messageType) {
        String title;
        String content;
        
        switch (messageType) {
            case "NEW_DISPUTE":
                title = "新纠纷申诉";
                content = "您有一个新的纠纷申诉需要处理，纠纷编号：" + dispute.getDisputeNo();
                break;
            case "DISPUTE_ASSIGNED":
                title = "纠纷已分配";
                content = "您的纠纷申诉已分配给管理员处理，纠纷编号：" + dispute.getDisputeNo();
                break;
            case "DISPUTE_RESOLVED":
                title = "纠纷已处理";
                content = "您的纠纷申诉已处理完成，纠纷编号：" + dispute.getDisputeNo() + "，处理结果：" + dispute.getResult();
                break;
            default:
                title = "纠纷通知";
                content = "纠纷编号：" + dispute.getDisputeNo();
        }
        
        Notification notification1 = new Notification();
        notification1.setUserId(dispute.getInitiatorId());
        notification1.setTitle(title);
        notification1.setContent(content);
        notification1.setType("DISPUTE");
        notification1.setRelatedId(dispute.getId());
        notification1.setIsRead(0);
        notificationMapper.insert(notification1);
        
        Notification notification2 = new Notification();
        notification2.setUserId(dispute.getRespondentId());
        notification2.setTitle(title);
        notification2.setContent(content);
        notification2.setType("DISPUTE");
        notification2.setRelatedId(dispute.getId());
        notification2.setIsRead(0);
        notificationMapper.insert(notification2);
        
        OrderMessage message = OrderMessage.builder()
                .orderId(dispute.getOrderId())
                .orderNo(dispute.getDisputeNo())
                .oldStatus(0)
                .newStatus(0)
                .customerId(dispute.getInitiatorType().equals("CUSTOMER") ? dispute.getInitiatorId() : dispute.getRespondentId())
                .artistId(dispute.getInitiatorType().equals("ARTIST") ? dispute.getInitiatorId() : dispute.getRespondentId())
                .title(title)
                .messageType(messageType)
                .build();
        
        messageProducer.sendNotificationMessage(message);
    }
}
