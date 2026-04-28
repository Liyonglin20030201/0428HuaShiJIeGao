package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.WithdrawDTO;
import com.artist.platform.entity.Withdraw;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.WithdrawService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/withdraw")
public class WithdrawController {
    
    @Autowired
    private WithdrawService withdrawService;
    
    @GetMapping("/my")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Page<WithdrawDTO>> getMyWithdraws(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        Page<WithdrawDTO> withdraws = withdrawService.getUserWithdraws(userDetails.getId(), page, size, status);
        return Result.success(withdraws, withdraws.getTotal());
    }
    
    @PostMapping("/apply")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Withdraw> applyWithdraw(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody Map<String, Object> params) {
        
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        String bankName = (String) params.get("bankName");
        String bankAccount = (String) params.get("bankAccount");
        String accountName = (String) params.get("accountName");
        String alipayAccount = (String) params.get("alipayAccount");
        String remark = (String) params.get("remark");
        
        Withdraw withdraw = withdrawService.createWithdraw(
                userDetails.getId(),
                amount,
                bankName,
                bankAccount,
                accountName,
                alipayAccount,
                remark
        );
        
        return Result.success(withdraw);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<WithdrawDTO> getWithdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        WithdrawDTO withdraw = withdrawService.getWithdrawById(id, userDetails.getId());
        return Result.success(withdraw);
    }
    
    @GetMapping("/limits")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Map<String, BigDecimal>> getWithdrawLimits() {
        Map<String, BigDecimal> limits = new HashMap<>();
        limits.put("minWithdraw", new BigDecimal("100"));
        limits.put("maxWithdraw", new BigDecimal("50000"));
        return Result.success(limits);
    }
}
