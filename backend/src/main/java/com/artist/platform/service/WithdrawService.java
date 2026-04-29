package com.artist.platform.service;

import com.artist.platform.dto.WithdrawDTO;
import com.artist.platform.entity.Withdraw;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.math.BigDecimal;

public interface WithdrawService {
    
    Withdraw createWithdraw(Long userId, BigDecimal amount, String bankName, String bankAccount, 
                            String accountName, String alipayAccount, String remark);
    
    WithdrawDTO getWithdrawById(Long withdrawId, Long userId);
    
    Page<WithdrawDTO> getUserWithdraws(Long userId, int page, int size, Integer status);
    
    Page<WithdrawDTO> getAllWithdraws(int page, int size, Integer status);
    
    boolean approveWithdraw(Long withdrawId, Long adminId, String adminRemark);
    
    boolean rejectWithdraw(Long withdrawId, Long adminId, String adminRemark);
    
    boolean confirmTransfer(Long withdrawId, Long adminId);
}
