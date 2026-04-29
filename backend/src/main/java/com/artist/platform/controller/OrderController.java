package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.OrderDTO;
import com.artist.platform.dto.SubmissionDTO;
import com.artist.platform.entity.Orders;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.OrderService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping("/my")
    public Result<Page<OrderDTO>> getMyOrders(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        
        Page<OrderDTO> orders;
        
        if ("ARTIST".equals(userDetails.getRole())) {
            orders = orderService.getArtistOrders(userDetails.getId(), page, size, status);
        } else {
            orders = orderService.getCustomerOrders(userDetails.getId(), page, size, status);
        }
        
        return Result.success(orders, orders.getTotal());
    }
    
    @GetMapping("/customer/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Page<OrderDTO>> getCustomerOrders(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        Page<OrderDTO> orders = orderService.getCustomerOrders(userDetails.getId(), page, size, status);
        return Result.success(orders, orders.getTotal());
    }
    
    @GetMapping("/artist/my")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Page<OrderDTO>> getArtistOrders(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        Page<OrderDTO> orders = orderService.getArtistOrders(userDetails.getId(), page, size, status);
        return Result.success(orders, orders.getTotal());
    }
    
    @GetMapping("/{id}")
    public Result<OrderDTO> getOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        OrderDTO order = orderService.getOrderById(id);
        return Result.success(order);
    }
    
    @PostMapping("/{id}/start-work")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Void> startWork(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean success = orderService.startWork(id, userDetails.getId());
        if (success) {
            return Result.success();
        }
        return Result.error("开始创作失败");
    }
    
    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Void> submitWork(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody SubmissionDTO submissionDTO) {
        boolean success = orderService.submitWork(
                id,
                userDetails.getId(),
                submissionDTO.getDescription(),
                submissionDTO.getPreviewImages() != null ? com.alibaba.fastjson.JSON.toJSONString(submissionDTO.getPreviewImages()) : null,
                submissionDTO.getSourceFiles() != null ? com.alibaba.fastjson.JSON.toJSONString(submissionDTO.getSourceFiles()) : null
        );
        if (success) {
            return Result.success();
        }
        return Result.error("提交稿件失败");
    }
    
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Void> acceptOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean success = orderService.acceptOrder(id, userDetails.getId());
        if (success) {
            return Result.success();
        }
        return Result.error("验收失败");
    }
    
    @PostMapping("/{id}/cancel")
    public Result<Void> cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody(required = false) Map<String, String> params) {
        String reason = params != null ? params.get("reason") : "用户取消";
        boolean success = orderService.cancelOrder(id, userDetails.getId(), reason);
        if (success) {
            return Result.success();
        }
        return Result.error("取消订单失败");
    }
}
