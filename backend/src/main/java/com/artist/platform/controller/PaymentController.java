package com.artist.platform.controller;

import cn.hutool.core.util.IdUtil;
import com.artist.platform.common.Result;
import com.artist.platform.entity.Payment;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @PostMapping("/deposit/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Map<String, String>> createDepositPayment(
            @PathVariable Long orderId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Payment payment = paymentService.createDepositPayment(orderId, userDetails.getId());
        
        Map<String, String> result = new HashMap<>();
        result.put("paymentNo", payment.getPaymentNo());
        result.put("amount", payment.getAmount().toString());
        
        return Result.success(result);
    }
    
    @PostMapping("/balance/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Map<String, String>> createBalancePayment(
            @PathVariable Long orderId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Payment payment = paymentService.createBalancePayment(orderId, userDetails.getId());
        
        Map<String, String> result = new HashMap<>();
        result.put("paymentNo", payment.getPaymentNo());
        result.put("amount", payment.getAmount().toString());
        
        return Result.success(result);
    }
    
    @GetMapping(value = "/pay/{paymentNo}", produces = MediaType.TEXT_HTML_VALUE)
    public String pay(@PathVariable String paymentNo) {
        return paymentService.createPaymentForm(paymentNo);
    }
    
    @PostMapping("/simulate/{paymentNo}")
    public Result<Void> simulatePayment(@PathVariable String paymentNo) {
        Payment payment = paymentService.getPaymentByNo(paymentNo);
        if (payment == null) {
            return Result.error("支付记录不存在");
        }
        
        String tradeNo = "SIM" + IdUtil.getSnowflakeNextIdStr();
        
        boolean success = paymentService.handlePaymentNotify(paymentNo, tradeNo, payment.getAmount());
        
        if (success) {
            return Result.success();
        }
        return Result.error("支付处理失败");
    }
    
    @PostMapping("/notify")
    public String notify(@RequestParam Map<String, String> params) {
        String paymentNo = params.get("out_trade_no");
        String tradeNo = params.get("trade_no");
        String totalAmount = params.get("total_amount");
        
        if (paymentNo != null && tradeNo != null && totalAmount != null) {
            java.math.BigDecimal amount = new java.math.BigDecimal(totalAmount);
            boolean success = paymentService.handlePaymentNotify(paymentNo, tradeNo, amount);
            if (success) {
                return "success";
            }
        }
        
        return "fail";
    }
    
    @GetMapping("/return")
    public String returnUrl(@RequestParam Map<String, String> params) {
        String paymentNo = params.get("out_trade_no");
        
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><meta charset=\"UTF-8\"><title>支付结果</title>");
        html.append("<script>window.location.href='http://localhost:3000/user/order';</script>");
        html.append("</head><body>");
        html.append("<h1>支付处理中，正在跳转...</h1>");
        html.append("</body></html>");
        
        return html.toString();
    }
    
    @GetMapping("/{paymentNo}")
    public Result<Payment> getPayment(@PathVariable String paymentNo) {
        Payment payment = paymentService.getPaymentByNo(paymentNo);
        return Result.success(payment);
    }
    
    @GetMapping("/order/{orderId}/deposit")
    public Result<Payment> getDepositPayment(@PathVariable Long orderId) {
        Payment payment = paymentService.getDepositPayment(orderId);
        return Result.success(payment);
    }
    
    @GetMapping("/order/{orderId}/balance")
    public Result<Payment> getBalancePayment(@PathVariable Long orderId) {
        Payment payment = paymentService.getBalancePayment(orderId);
        return Result.success(payment);
    }
}
