package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.entity.WatermarkConfig;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.WatermarkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/watermark")
public class WatermarkController {
    
    @Autowired
    private WatermarkService watermarkService;
    
    @GetMapping("/config")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<WatermarkConfig> getConfig(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        
        WatermarkConfig config = watermarkService.getOrCreateConfig(userDetails.getId());
        return Result.success(config);
    }
    
    @PutMapping("/config")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<WatermarkConfig> updateConfig(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody WatermarkConfig config) {
        
        WatermarkConfig updated = watermarkService.updateConfig(userDetails.getId(), config);
        return Result.success(updated);
    }
    
    @PostMapping("/generate-preview")
    @PreAuthorize("hasRole('ARTIST')")
    public Result<Map<String, String>> generatePreview(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long customerId) {
        
        Long targetCustomerId = customerId != null ? customerId : 0L;
        
        String previewUrl = watermarkService.generateWatermarkedPreview(
                file, targetCustomerId, userDetails.getId());
        
        Map<String, String> result = new HashMap<>();
        result.put("previewUrl", previewUrl);
        
        return Result.success(result);
    }
}
