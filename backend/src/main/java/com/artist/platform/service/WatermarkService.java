package com.artist.platform.service;

import com.artist.platform.entity.WatermarkConfig;
import org.springframework.web.multipart.MultipartFile;

public interface WatermarkService {
    
    WatermarkConfig getOrCreateConfig(Long artistId);
    
    WatermarkConfig updateConfig(Long artistId, WatermarkConfig config);
    
    String generateWatermarkedPreview(MultipartFile file, Long customerId, Long artistId);
    
    String generateWatermarkedPreview(String originalFileUrl, Long customerId, Long artistId);
    
    byte[] addDynamicWatermark(byte[] imageData, Long customerId, Long artistId, 
                                 String watermarkText, String position, 
                                 java.math.BigDecimal opacity, String color);
}
