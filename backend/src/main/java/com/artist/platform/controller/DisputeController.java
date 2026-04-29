package com.artist.platform.controller;

import cn.hutool.json.JSONUtil;
import com.artist.platform.common.Result;
import com.artist.platform.entity.Blacklist;
import com.artist.platform.entity.Dispute;
import com.artist.platform.entity.DisputeEvidence;
import com.artist.platform.entity.User;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.DisputeService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/dispute")
public class DisputeController {
    
    @Autowired
    private DisputeService disputeService;
    
    @PostMapping
    public Result<Dispute> initiateDispute(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long orderId,
            @RequestParam String initiatorType,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String disputeType,
            @RequestParam(required = false) List<String> evidenceUrls) {
        
        Dispute dispute = disputeService.initiateDispute(
                userDetails.getId(), initiatorType, orderId, title, description, disputeType, evidenceUrls);
        return Result.success(dispute);
    }
    
    @GetMapping("/{disputeId}")
    public Result<Dispute> getDisputeById(
            @PathVariable Long disputeId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Dispute dispute = disputeService.getDisputeById(disputeId, userDetails.getId());
        return Result.success(dispute);
    }
    
    @GetMapping("/my")
    public Result<Page<Dispute>> getMyDisputes(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Dispute> disputes = disputeService.getUserDisputes(userDetails.getId(), page, size);
        return Result.success(disputes, disputes.getTotal());
    }
    
    @GetMapping("/admin/list")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<Dispute>> getAdminDisputes(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Dispute> disputes = disputeService.getAdminDisputes(status, page, size);
        return Result.success(disputes, disputes.getTotal());
    }
    
    @PutMapping("/{disputeId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Dispute> assignDispute(
            @PathVariable Long disputeId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Dispute dispute = disputeService.assignDispute(disputeId, userDetails.getId());
        return Result.success(dispute);
    }
    
    @PutMapping("/{disputeId}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Dispute> resolveDispute(
            @PathVariable Long disputeId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam String processContent,
            @RequestParam String result,
            @RequestParam(required = false) BigDecimal refundAmount,
            @RequestParam(required = false, defaultValue = "0") Integer deductCreditInitiator,
            @RequestParam(required = false, defaultValue = "0") Integer deductCreditRespondent,
            @RequestParam(required = false, defaultValue = "0") Integer addToBlacklistInitiator,
            @RequestParam(required = false, defaultValue = "0") Integer addToBlacklistRespondent,
            @RequestParam(required = false) String blacklistReason) {
        
        Dispute dispute = disputeService.resolveDispute(
                disputeId, userDetails.getId(), processContent, result, refundAmount,
                deductCreditInitiator, deductCreditRespondent,
                addToBlacklistInitiator, addToBlacklistRespondent, blacklistReason);
        return Result.success(dispute);
    }
    
    @PostMapping("/{disputeId}/evidence")
    public Result<DisputeEvidence> addEvidence(
            @PathVariable Long disputeId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam String evidenceType,
            @RequestParam(required = false) Long relatedId,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String fileUrl) {
        
        DisputeEvidence evidence = disputeService.addEvidence(
                disputeId, userDetails.getId(), evidenceType, relatedId, description, fileUrl);
        return Result.success(evidence);
    }
    
    @GetMapping("/{disputeId}/evidences")
    public Result<List<DisputeEvidence>> getDisputeEvidences(
            @PathVariable Long disputeId) {
        
        List<DisputeEvidence> evidences = disputeService.getDisputeEvidences(disputeId);
        return Result.success(evidences);
    }
    
    @GetMapping("/blacklist/check")
    public Result<Map<String, Object>> checkBlacklist(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        boolean blacklisted = disputeService.isUserBlacklisted(userDetails.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("blacklisted", blacklisted);
        
        if (blacklisted) {
            Blacklist record = disputeService.getBlacklistRecord(userDetails.getId());
            result.put("record", record);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/blacklist/my-record")
    public Result<Blacklist> getMyBlacklistRecord(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Blacklist record = disputeService.getBlacklistRecord(userDetails.getId());
        return Result.success(record);
    }
    
    @GetMapping("/admin/blacklist")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<Blacklist>> getBlacklistRecords(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Blacklist> records = disputeService.getBlacklistRecords(page, size);
        return Result.success(records, records.getTotal());
    }
    
    @DeleteMapping("/admin/blacklist/{blacklistId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> removeFromBlacklist(
            @PathVariable Long blacklistId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        boolean result = disputeService.removeFromBlacklist(blacklistId, userDetails.getId());
        return Result.success(result);
    }
}
