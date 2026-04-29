package com.artist.platform.service;

import com.artist.platform.entity.Payment;

import java.math.BigDecimal;

public interface PaymentService {
    
    Payment createDepositPayment(Long orderId, Long userId);
    
    Payment createBalancePayment(Long orderId, Long userId);
    
    String createPaymentForm(String paymentNo);
    
    boolean handlePaymentNotify(String orderNo, String tradeNo, BigDecimal amount);
    
    Payment getPaymentByNo(String paymentNo);
    
    Payment getDepositPayment(Long orderId);
    
    Payment getBalancePayment(Long orderId);
}
