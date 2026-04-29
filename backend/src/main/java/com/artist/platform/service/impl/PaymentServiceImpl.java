package com.artist.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import com.artist.platform.common.enums.OrderStatusEnum;
import com.artist.platform.common.enums.PaymentStatusEnum;
import com.artist.platform.entity.BalanceRecord;
import com.artist.platform.entity.Orders;
import com.artist.platform.entity.Payment;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.BalanceRecordMapper;
import com.artist.platform.mapper.OrdersMapper;
import com.artist.platform.mapper.PaymentMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.mq.MessageProducer;
import com.artist.platform.mq.OrderMessage;
import com.artist.platform.service.OrderService;
import com.artist.platform.service.PaymentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {
    
    @Autowired
    private PaymentMapper paymentMapper;
    
    @Autowired
    private OrdersMapper ordersMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BalanceRecordMapper balanceRecordMapper;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private MessageProducer messageProducer;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Payment createDepositPayment(Long orderId, Long userId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getCustomerId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (!OrderStatusEnum.PENDING_PAYMENT.getCode().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许支付定金");
        }
        
        Payment existing = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderId, orderId)
                        .eq(Payment::getPaymentType, "DEPOSIT")
                        .eq(Payment::getDeleted, 0)
        );
        
        if (existing != null) {
            if (PaymentStatusEnum.PENDING.getCode().equals(existing.getStatus())) {
                return existing;
            }
            throw new IllegalArgumentException("定金已支付或订单状态异常");
        }
        
        Payment payment = new Payment();
        payment.setPaymentNo(generatePaymentNo());
        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setAmount(order.getDepositAmount());
        payment.setPaymentType("DEPOSIT");
        payment.setPayMethod("ALIPAY");
        payment.setStatus(PaymentStatusEnum.PENDING.getCode());
        
        paymentMapper.insert(payment);
        
        log.info("创建定金支付记录：支付单号{}，订单{}，金额{}", payment.getPaymentNo(), orderId, payment.getAmount());
        return payment;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Payment createBalancePayment(Long orderId, Long userId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getCustomerId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (!OrderStatusEnum.ACCEPTED.getCode().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许支付尾款，请先验收稿件");
        }
        
        Payment depositPayment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderId, orderId)
                        .eq(Payment::getPaymentType, "DEPOSIT")
                        .eq(Payment::getStatus, PaymentStatusEnum.PAID.getCode())
                        .eq(Payment::getDeleted, 0)
        );
        
        if (depositPayment == null) {
            throw new IllegalArgumentException("定金未支付，无法支付尾款");
        }
        
        Payment existing = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderId, orderId)
                        .eq(Payment::getPaymentType, "BALANCE")
                        .eq(Payment::getDeleted, 0)
        );
        
        if (existing != null) {
            if (PaymentStatusEnum.PENDING.getCode().equals(existing.getStatus())) {
                return existing;
            }
            throw new IllegalArgumentException("尾款已支付或订单状态异常");
        }
        
        Payment payment = new Payment();
        payment.setPaymentNo(generatePaymentNo());
        payment.setOrderId(orderId);
        payment.setUserId(userId);
        payment.setAmount(order.getBalanceAmount());
        payment.setPaymentType("BALANCE");
        payment.setPayMethod("ALIPAY");
        payment.setStatus(PaymentStatusEnum.PENDING.getCode());
        
        paymentMapper.insert(payment);
        
        log.info("创建尾款支付记录：支付单号{}，订单{}，金额{}", payment.getPaymentNo(), orderId, payment.getAmount());
        return payment;
    }
    
    @Override
    public String createPaymentForm(String paymentNo) {
        Payment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getPaymentNo, paymentNo)
                        .eq(Payment::getDeleted, 0)
        );
        
        if (payment == null) {
            throw new IllegalArgumentException("支付记录不存在");
        }
        if (!PaymentStatusEnum.PENDING.getCode().equals(payment.getStatus())) {
            throw new IllegalArgumentException("支付状态异常");
        }
        
        Orders order = ordersMapper.selectById(payment.getOrderId());
        
        String subject = "DEPOSIT".equals(payment.getPaymentType()) ? 
                "订单定金-" + order.getTitle() : 
                "订单尾款-" + order.getTitle();
        
        String form = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>支付宝模拟支付</title>\n" +
                "    <style>\n" +
                "        body { font-family: Arial, sans-serif; text-align: center; padding: 50px; }\n" +
                "        .container { max-width: 500px; margin: 0 auto; border: 1px solid #ddd; border-radius: 10px; padding: 30px; }\n" +
                "        h1 { color: #1a73e8; }\n" +
                "        .amount { font-size: 36px; color: #ea4335; margin: 20px 0; }\n" +
                "        .btn { background: #1a73e8; color: white; border: none; padding: 15px 40px; font-size: 18px; border-radius: 5px; cursor: pointer; }\n" +
                "        .btn:hover { background: #1557b0; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <h1>支付宝沙箱模拟支付</h1>\n" +
                "        <p style=\"color: #666;\">支付单号：" + paymentNo + "</p>\n" +
                "        <p style=\"color: #666;\">订单：" + subject + "</p>\n" +
                "        <div class=\"amount\">¥ " + payment.getAmount() + "</div>\n" +
                "        <p style=\"color: #999; margin-bottom: 30px;\">这是一个模拟支付页面，点击按钮模拟支付成功</p>\n" +
                "        <button class=\"btn\" onclick=\"simulatePayment()\">模拟支付成功</button>\n" +
                "    </div>\n" +
                "    <script>\n" +
                "        function simulatePayment() {\n" +
                "            var xhr = new XMLHttpRequest();\n" +
                "            xhr.open('POST', '/api/payment/simulate/" + paymentNo + "', true);\n" +
                "            xhr.setRequestHeader('Content-Type', 'application/json');\n" +
                "            xhr.onreadystatechange = function() {\n" +
                "                if (xhr.readyState === 4) {\n" +
                "                    if (xhr.status === 200) {\n" +
                "                        alert('支付成功！');\n" +
                "                        window.location.href = 'http://localhost:3000/user/order';\n" +
                "                    } else {\n" +
                "                        alert('支付失败：' + xhr.responseText);\n" +
                "                    }\n" +
                "                }\n" +
                "            };\n" +
                "            xhr.send();\n" +
                "        }\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
        
        log.info("生成支付表单：支付单号{}", paymentNo);
        return form;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handlePaymentNotify(String paymentNo, String tradeNo, BigDecimal amount) {
        Payment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getPaymentNo, paymentNo)
                        .eq(Payment::getDeleted, 0)
        );
        
        if (payment == null) {
            log.error("支付回调失败，支付记录不存在：{}", paymentNo);
            return false;
        }
        
        if (PaymentStatusEnum.PAID.getCode().equals(payment.getStatus())) {
            log.warn("支付已处理：{}", paymentNo);
            return true;
        }
        
        if (payment.getAmount().compareTo(amount) != 0) {
            log.error("支付金额不匹配：预期{}，实际{}", payment.getAmount(), amount);
            return false;
        }
        
        payment.setStatus(PaymentStatusEnum.PAID.getCode());
        payment.setTradeNo(tradeNo);
        payment.setPaidTime(LocalDateTime.now());
        paymentMapper.updateById(payment);
        
        Orders order = ordersMapper.selectById(payment.getOrderId());
        
        if ("DEPOSIT".equals(payment.getPaymentType())) {
            Integer oldStatus = order.getStatus();
            order.setStatus(OrderStatusEnum.DEPOSIT_PAID.getCode());
            ordersMapper.updateById(order);
            
            OrderMessage message = OrderMessage.builder()
                    .orderId(order.getId())
                    .orderNo(order.getOrderNo())
                    .oldStatus(oldStatus)
                    .newStatus(OrderStatusEnum.DEPOSIT_PAID.getCode())
                    .customerId(order.getCustomerId())
                    .artistId(order.getArtistId())
                    .title(order.getTitle())
                    .messageType("PAYMENT_STATUS")
                    .build();
            
            messageProducer.sendPaymentStatusMessage(message);
            
            log.info("定金支付成功，订单{}状态更新为：定金已支付", order.getId());
        } else if ("BALANCE".equals(payment.getPaymentType())) {
            User artist = userMapper.selectById(order.getArtistId());
            if (artist != null) {
                artist.setBalance(artist.getBalance().add(order.getTotalAmount()));
                userMapper.updateById(artist);
                
                BalanceRecord balanceRecord = new BalanceRecord();
                balanceRecord.setUserId(artist.getId());
                balanceRecord.setAmount(order.getTotalAmount());
                balanceRecord.setType("ORDER_INCOME");
                balanceRecord.setRelatedId(order.getId());
                balanceRecord.setDescription("订单收入：" + order.getTitle());
                balanceRecordMapper.insert(balanceRecord);
            }
            
            Integer oldStatus = order.getStatus();
            order.setStatus(OrderStatusEnum.COMPLETED.getCode());
            ordersMapper.updateById(order);
            
            OrderMessage message = OrderMessage.builder()
                    .orderId(order.getId())
                    .orderNo(order.getOrderNo())
                    .oldStatus(oldStatus)
                    .newStatus(OrderStatusEnum.COMPLETED.getCode())
                    .customerId(order.getCustomerId())
                    .artistId(order.getArtistId())
                    .title(order.getTitle())
                    .messageType("ORDER_STATUS")
                    .build();
            
            messageProducer.sendOrderStatusMessage(message);
            
            log.info("尾款支付成功，订单{}完成，金额{}已转入画师账户", order.getId(), order.getTotalAmount());
        }
        
        return true;
    }
    
    @Override
    public Payment getPaymentByNo(String paymentNo) {
        return paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getPaymentNo, paymentNo)
                        .eq(Payment::getDeleted, 0)
        );
    }
    
    @Override
    public Payment getDepositPayment(Long orderId) {
        return paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderId, orderId)
                        .eq(Payment::getPaymentType, "DEPOSIT")
                        .eq(Payment::getDeleted, 0)
        );
    }
    
    @Override
    public Payment getBalancePayment(Long orderId) {
        return paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>()
                        .eq(Payment::getOrderId, orderId)
                        .eq(Payment::getPaymentType, "BALANCE")
                        .eq(Payment::getDeleted, 0)
        );
    }
    
    private String generatePaymentNo() {
        return "PAY" + IdUtil.getSnowflakeNextIdStr();
    }
}
