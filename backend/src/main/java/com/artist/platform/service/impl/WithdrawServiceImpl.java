package com.artist.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import com.artist.platform.common.enums.WithdrawStatusEnum;
import com.artist.platform.dto.WithdrawDTO;
import com.artist.platform.entity.BalanceRecord;
import com.artist.platform.entity.User;
import com.artist.platform.entity.Withdraw;
import com.artist.platform.mapper.BalanceRecordMapper;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.mapper.WithdrawMapper;
import com.artist.platform.service.WithdrawService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WithdrawServiceImpl implements WithdrawService {
    
    private static final BigDecimal MIN_WITHDRAW = new BigDecimal("100");
    private static final BigDecimal MAX_WITHDRAW = new BigDecimal("50000");
    
    @Autowired
    private WithdrawMapper withdrawMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BalanceRecordMapper balanceRecordMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Withdraw createWithdraw(Long userId, BigDecimal amount, String bankName, String bankAccount,
                                    String accountName, String alipayAccount, String remark) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        if (amount.compareTo(MIN_WITHDRAW) < 0) {
            throw new IllegalArgumentException("提现金额最低为" + MIN_WITHDRAW + "元");
        }
        if (amount.compareTo(MAX_WITHDRAW) > 0) {
            throw new IllegalArgumentException("提现金额最高为" + MAX_WITHDRAW + "元");
        }
        if (amount.compareTo(user.getBalance()) > 0) {
            throw new IllegalArgumentException("账户余额不足");
        }
        
        Withdraw pending = withdrawMapper.selectOne(
                new LambdaQueryWrapper<Withdraw>()
                        .eq(Withdraw::getUserId, userId)
                        .eq(Withdraw::getStatus, WithdrawStatusEnum.PENDING.getCode())
                        .eq(Withdraw::getDeleted, 0)
        );
        
        if (pending != null) {
            throw new IllegalArgumentException("您有一笔待审核的提现申请，请等待审核完成后再申请");
        }
        
        user.setBalance(user.getBalance().subtract(amount));
        userMapper.updateById(user);
        
        Withdraw withdraw = new Withdraw();
        withdraw.setWithdrawNo(generateWithdrawNo());
        withdraw.setUserId(userId);
        withdraw.setAmount(amount);
        withdraw.setBankName(bankName);
        withdraw.setBankAccount(bankAccount);
        withdraw.setAccountName(accountName);
        withdraw.setAlipayAccount(alipayAccount);
        withdraw.setRemark(remark);
        withdraw.setStatus(WithdrawStatusEnum.PENDING.getCode());
        
        withdrawMapper.insert(withdraw);
        
        BalanceRecord balanceRecord = new BalanceRecord();
        balanceRecord.setUserId(userId);
        balanceRecord.setAmount(amount.negate());
        balanceRecord.setType("WITHDRAW_FROZEN");
        balanceRecord.setRelatedId(withdraw.getId());
        balanceRecord.setDescription("提现申请冻结：" + amount + "元");
        
        balanceRecordMapper.insert(balanceRecord);
        
        log.info("用户{}申请提现{}元，提现单号：{}", userId, amount, withdraw.getWithdrawNo());
        
        return withdraw;
    }
    
    @Override
    public WithdrawDTO getWithdrawById(Long withdrawId, Long userId) {
        Withdraw withdraw = withdrawMapper.selectById(withdrawId);
        if (withdraw == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        
        if (!withdraw.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权查看此提现记录");
        }
        
        return convertToDTO(withdraw);
    }
    
    @Override
    public Page<WithdrawDTO> getUserWithdraws(Long userId, int page, int size, Integer status) {
        Page<Withdraw> withdrawPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Withdraw> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Withdraw::getUserId, userId);
        wrapper.eq(Withdraw::getDeleted, 0);
        
        if (status != null) {
            wrapper.eq(Withdraw::getStatus, status);
        }
        
        wrapper.orderByDesc(Withdraw::getCreateTime);
        
        withdrawMapper.selectPage(withdrawPage, wrapper);
        
        Page<WithdrawDTO> dtoPage = new Page<>(withdrawPage.getCurrent(), withdrawPage.getSize(), withdrawPage.getTotal());
        dtoPage.setRecords(withdrawPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    public Page<WithdrawDTO> getAllWithdraws(int page, int size, Integer status) {
        Page<Withdraw> withdrawPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Withdraw> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Withdraw::getDeleted, 0);
        
        if (status != null) {
            wrapper.eq(Withdraw::getStatus, status);
        }
        
        wrapper.orderByDesc(Withdraw::getCreateTime);
        
        withdrawMapper.selectPage(withdrawPage, wrapper);
        
        Page<WithdrawDTO> dtoPage = new Page<>(withdrawPage.getCurrent(), withdrawPage.getSize(), withdrawPage.getTotal());
        dtoPage.setRecords(withdrawPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return dtoPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean approveWithdraw(Long withdrawId, Long adminId, String adminRemark) {
        Withdraw withdraw = withdrawMapper.selectById(withdrawId);
        if (withdraw == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        
        if (!WithdrawStatusEnum.PENDING.getCode().equals(withdraw.getStatus())) {
            throw new IllegalArgumentException("提现状态不允许审核");
        }
        
        withdraw.setStatus(WithdrawStatusEnum.APPROVED.getCode());
        withdraw.setAdminId(adminId);
        withdraw.setAdminRemark(adminRemark);
        
        withdrawMapper.updateById(withdraw);
        
        log.info("管理员{}审核通过提现申请：{}", adminId, withdraw.getWithdrawNo());
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rejectWithdraw(Long withdrawId, Long adminId, String adminRemark) {
        Withdraw withdraw = withdrawMapper.selectById(withdrawId);
        if (withdraw == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        
        if (!WithdrawStatusEnum.PENDING.getCode().equals(withdraw.getStatus())) {
            throw new IllegalArgumentException("提现状态不允许审核");
        }
        
        withdraw.setStatus(WithdrawStatusEnum.REJECTED.getCode());
        withdraw.setAdminId(adminId);
        withdraw.setAdminRemark(adminRemark);
        
        withdrawMapper.updateById(withdraw);
        
        User user = userMapper.selectById(withdraw.getUserId());
        if (user != null) {
            user.setBalance(user.getBalance().add(withdraw.getAmount()));
            userMapper.updateById(user);
            
            BalanceRecord balanceRecord = new BalanceRecord();
            balanceRecord.setUserId(withdraw.getUserId());
            balanceRecord.setAmount(withdraw.getAmount());
            balanceRecord.setType("WITHDRAW_RETURN");
            balanceRecord.setRelatedId(withdraw.getId());
            balanceRecord.setDescription("提现拒绝，金额退回：" + withdraw.getAmount() + "元");
            
            balanceRecordMapper.insert(balanceRecord);
        }
        
        log.info("管理员{}拒绝提现申请：{}，原因：{}", adminId, withdraw.getWithdrawNo(), adminRemark);
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmTransfer(Long withdrawId, Long adminId) {
        Withdraw withdraw = withdrawMapper.selectById(withdrawId);
        if (withdraw == null) {
            throw new IllegalArgumentException("提现记录不存在");
        }
        
        if (!WithdrawStatusEnum.APPROVED.getCode().equals(withdraw.getStatus())) {
            throw new IllegalArgumentException("提现状态不允许确认转账");
        }
        
        withdraw.setStatus(WithdrawStatusEnum.TRANSFERRED.getCode());
        withdraw.setTransferTime(LocalDateTime.now());
        
        withdrawMapper.updateById(withdraw);
        
        BalanceRecord balanceRecord = new BalanceRecord();
        balanceRecord.setUserId(withdraw.getUserId());
        balanceRecord.setAmount(withdraw.getAmount().negate());
        balanceRecord.setType("WITHDRAW_COMPLETE");
        balanceRecord.setRelatedId(withdraw.getId());
        balanceRecord.setDescription("提现完成：" + withdraw.getAmount() + "元");
        
        balanceRecordMapper.insert(balanceRecord);
        
        log.info("管理员{}确认转账完成：{}，金额：{}", adminId, withdraw.getWithdrawNo(), withdraw.getAmount());
        
        return true;
    }
    
    private String generateWithdrawNo() {
        return "WD" + IdUtil.getSnowflakeNextIdStr();
    }
    
    private WithdrawDTO convertToDTO(Withdraw withdraw) {
        WithdrawDTO dto = new WithdrawDTO();
        BeanUtils.copyProperties(withdraw, dto);
        
        User user = userMapper.selectById(withdraw.getUserId());
        if (user != null) {
            dto.setUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
            dto.setUserAvatar(user.getAvatar());
        }
        
        return dto;
    }
}
