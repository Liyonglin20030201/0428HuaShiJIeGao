package com.artist.platform.controller;

import cn.hutool.json.JSONUtil;
import com.artist.platform.common.Result;
import com.artist.platform.entity.Draft;
import com.artist.platform.entity.DraftAnnotation;
import com.artist.platform.entity.PreviewShare;
import com.artist.platform.entity.SubmissionVersion;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.BlockchainService;
import com.artist.platform.service.DraftService;
import com.artist.platform.service.WatermarkService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/draft")
public class DraftController {
    
    @Autowired
    private DraftService draftService;
    
    @Autowired
    private WatermarkService watermarkService;
    
    @Autowired
    private BlockchainService blockchainService;
    
    @PostMapping
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Draft> createDraft(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) Long orderId,
            @RequestParam String title,
            @RequestParam(required = false) String versionName,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) Long parentId) {
        
        Draft draft = draftService.createDraft(
                userDetails.getId(), orderId, title, versionName, content, file, parentId);
        return Result.success(draft);
    }
    
    @PutMapping("/{draftId}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Draft> updateDraft(
            @PathVariable Long draftId,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) MultipartFile file) {
        
        Draft draft = draftService.updateDraft(draftId, userDetails.getId(), title, content, file);
        return Result.success(draft);
    }
    
    @DeleteMapping("/{draftId}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Boolean> deleteDraft(
            @PathVariable Long draftId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        boolean result = draftService.deleteDraft(draftId, userDetails.getId());
        return Result.success(result);
    }
    
    @GetMapping("/{draftId}")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Draft> getDraftById(
            @PathVariable Long draftId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Draft draft = draftService.getDraftById(draftId, userDetails.getId());
        return Result.success(draft);
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Page<Draft>> getMyDrafts(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) Long orderId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<Draft> drafts = draftService.getArtistDrafts(userDetails.getId(), orderId, page, size);
        return Result.success(drafts, drafts.getTotal());
    }
    
    @GetMapping("/{draftId}/versions")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<List<Draft>> getDraftVersions(
            @PathVariable Long draftId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        List<Draft> versions = draftService.getDraftVersions(draftId, userDetails.getId());
        return Result.success(versions);
    }
    
    @PostMapping("/preview-share")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<PreviewShare> generatePreviewShare(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long draftId,
            @RequestParam Long orderId,
            @RequestParam(required = false) Integer expireHours,
            @RequestParam(required = false, defaultValue = "true") Boolean watermarkEnabled) {
        
        PreviewShare share = draftService.generatePreviewShare(
                draftId, userDetails.getId(), orderId, expireHours, watermarkEnabled);
        return Result.success(share);
    }
    
    @GetMapping("/preview/{shareToken}")
    public Result<Map<String, Object>> getPreviewByToken(
            @PathVariable String shareToken,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Long customerId = userDetails != null ? userDetails.getId() : null;
        if (customerId == null) {
            return Result.error("请先登录");
        }
        
        PreviewShare share = draftService.getPreviewShareByToken(shareToken, customerId);
        
        Draft draft = draftService.getDraftById(share.getDraftId(), share.getArtistId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("share", share);
        result.put("draft", draft);
        
        String previewUrl = draft.getFileUrl();
        if (share.getWatermarkEnabled() == 1 && draft.getFileUrl() != null) {
            try {
                previewUrl = watermarkService.generateWatermarkedPreview(
                        draft.getFileUrl(), customerId, share.getArtistId());
            } catch (Exception e) {
                log.warn("生成水印预览失败，使用原始文件: {}", e.getMessage());
            }
        }
        result.put("previewUrl", previewUrl);
        
        List<DraftAnnotation> annotations = draftService.getDraftAnnotations(draft.getId());
        result.put("annotations", annotations);
        
        return Result.success(result);
    }
    
    @PostMapping("/annotation")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<DraftAnnotation> addAnnotation(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long shareId,
            @RequestParam String annotationText,
            @RequestParam(required = false) java.math.BigDecimal positionX,
            @RequestParam(required = false) java.math.BigDecimal positionY,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Integer pageNumber) {
        
        DraftAnnotation annotation = draftService.addAnnotation(
                shareId, userDetails.getId(), annotationText, positionX, positionY, color, pageNumber);
        return Result.success(annotation);
    }
    
    @PutMapping("/annotation/{annotationId}/resolve")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Boolean> resolveAnnotation(
            @PathVariable Long annotationId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        boolean result = draftService.resolveAnnotation(annotationId, userDetails.getId());
        return Result.success(result);
    }
    
    @GetMapping("/{draftId}/annotations")
    public Result<List<DraftAnnotation>> getDraftAnnotations(
            @PathVariable Long draftId) {
        
        List<DraftAnnotation> annotations = draftService.getDraftAnnotations(draftId);
        return Result.success(annotations);
    }
    
    @PostMapping("/submission")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<SubmissionVersion> submitFinalVersion(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam Long orderId,
            @RequestParam(required = false) String versionName,
            @RequestParam(required = false) String description,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) String thumbnailUrl) {
        
        SubmissionVersion submission = draftService.submitFinalVersion(
                orderId, userDetails.getId(), versionName, description, file, thumbnailUrl);
        
        String blockchainProof = blockchainService.generateBlockchainProof(submission);
        String timestampProof = blockchainService.generateTimestampProof(submission);
        
        submission.setBlockchainProof(blockchainProof);
        submission.setTimestampProof(timestampProof);
        
        log.info("稿件存证完成：区块链哈希={}, 时间戳={}", blockchainProof, timestampProof);
        
        return Result.success(submission);
    }
    
    @GetMapping("/submission/order/{orderId}")
    public Result<Page<SubmissionVersion>> getOrderSubmissions(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<SubmissionVersion> submissions = draftService.getOrderSubmissions(orderId, page, size);
        return Result.success(submissions, submissions.getTotal());
    }
    
    @GetMapping("/submission/{submissionId}")
    public Result<SubmissionVersion> getSubmissionById(
            @PathVariable Long submissionId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Long userId = userDetails != null ? userDetails.getId() : null;
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        SubmissionVersion submission = draftService.getSubmissionById(submissionId, userId);
        return Result.success(submission);
    }
    
    @GetMapping("/submission/{submissionId}/download-check")
    public Result<Map<String, Object>> checkDownloadAllowed(
            @PathVariable Long submissionId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Long userId = userDetails != null ? userDetails.getId() : null;
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        boolean allowed = draftService.isDownloadAllowed(submissionId, userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("allowed", allowed);
        
        if (allowed) {
            SubmissionVersion submission = draftService.getSubmissionById(submissionId, userId);
            if (submission != null) {
                result.put("fileUrl", submission.getFileUrl());
                result.put("fileName", submission.getVersionName() + "." + submission.getFileType());
            }
        } else {
            result.put("message", "请先支付定金或确认验收后再下载原稿");
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/submission/{submissionId}/verify-proof")
    public Result<Map<String, Object>> verifyProof(
            @PathVariable Long submissionId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        Long userId = userDetails != null ? userDetails.getId() : null;
        if (userId == null) {
            return Result.error("请先登录");
        }
        
        SubmissionVersion submission = draftService.getSubmissionById(submissionId, userId);
        
        boolean blockchainValid = false;
        boolean timestampValid = false;
        
        if (submission.getBlockchainProof() != null) {
            blockchainValid = blockchainService.verifyProof(submission.getBlockchainProof(), submission);
        }
        
        if (submission.getTimestampProof() != null) {
            timestampValid = blockchainService.verifyProof(submission.getTimestampProof(), submission);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("blockchainProof", submission.getBlockchainProof());
        result.put("timestampProof", submission.getTimestampProof());
        result.put("blockchainValid", blockchainValid);
        result.put("timestampValid", timestampValid);
        result.put("overallValid", blockchainValid || timestampValid);
        
        return Result.success(result);
    }
}
