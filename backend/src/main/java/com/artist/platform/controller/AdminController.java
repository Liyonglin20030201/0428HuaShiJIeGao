package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.WithdrawDTO;
import com.artist.platform.entity.User;
import com.artist.platform.mapper.UserMapper;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.WithdrawService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private WithdrawService withdrawService;
    
    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Long totalUsers = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getDeleted, 0)
        );
        
        Long totalArtists = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, "ARTIST")
                        .eq(User::getDeleted, 0)
        );
        
        Long totalCustomers = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, "CUSTOMER")
                        .eq(User::getDeleted, 0)
        );
        
        stats.put("totalUsers", totalUsers);
        stats.put("totalArtists", totalArtists);
        stats.put("totalCustomers", totalCustomers);
        
        return Result.success(stats);
    }
    
    @GetMapping("/users")
    public Result<Page<User>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String keyword) {
        
        Page<User> userPage = new Page<>(page, size);
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getDeleted, 0);
        
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or()
                    .like(User::getNickname, keyword)
                    .or()
                    .like(User::getEmail, keyword)
            );
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        
        userMapper.selectPage(userPage, wrapper);
        
        return Result.success(userPage, userPage.getTotal());
    }
    
    @GetMapping("/users/{id}")
    public Result<User> getUser(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }
    
    @PutMapping("/users/{id}/enable")
    public Result<Void> enableUser(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> params) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Integer isEnabled = params.get("isEnabled");
        if (isEnabled == null) {
            return Result.error("参数错误");
        }
        
        user.setIsEnabled(isEnabled);
        userMapper.updateById(user);
        
        return Result.success();
    }
    
    @GetMapping("/withdraws")
    public Result<Page<WithdrawDTO>> getWithdraws(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        
        Page<WithdrawDTO> withdraws = withdrawService.getAllWithdraws(page, size, status);
        return Result.success(withdraws, withdraws.getTotal());
    }
    
    @GetMapping("/withdraws/{id}")
    public Result<WithdrawDTO> getWithdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl adminDetails) {
        
        WithdrawDTO withdraw = withdrawService.getWithdrawById(id, 0L);
        return Result.success(withdraw);
    }
    
    @PostMapping("/withdraws/{id}/approve")
    public Result<Void> approveWithdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl adminDetails,
            @RequestBody(required = false) Map<String, String> params) {
        
        String remark = params != null ? params.get("remark") : null;
        boolean success = withdrawService.approveWithdraw(id, adminDetails.getId(), remark);
        
        if (success) {
            return Result.success();
        }
        return Result.error("审核失败");
    }
    
    @PostMapping("/withdraws/{id}/reject")
    public Result<Void> rejectWithdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl adminDetails,
            @RequestBody(required = false) Map<String, String> params) {
        
        String remark = params != null ? params.get("remark") : "审核不通过";
        boolean success = withdrawService.rejectWithdraw(id, adminDetails.getId(), remark);
        
        if (success) {
            return Result.success();
        }
        return Result.error("拒绝失败");
    }
    
    @PostMapping("/withdraws/{id}/transfer")
    public Result<Void> confirmTransfer(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl adminDetails) {
        
        boolean success = withdrawService.confirmTransfer(id, adminDetails.getId());
        
        if (success) {
            return Result.success();
        }
        return Result.error("确认转账失败");
    }
}
