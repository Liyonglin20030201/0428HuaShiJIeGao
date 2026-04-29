package com.artist.platform.service.impl;

import cn.hutool.core.util.IdUtil;
import com.artist.platform.entity.WatermarkConfig;
import com.artist.platform.mapper.WatermarkConfigMapper;
import com.artist.platform.service.FileService;
import com.artist.platform.service.WatermarkService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class WatermarkServiceImpl implements WatermarkService {
    
    @Autowired
    private WatermarkConfigMapper watermarkConfigMapper;
    
    @Autowired
    private FileService fileService;
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.url-prefix}")
    private String urlPrefix;
    
    @Override
    public WatermarkConfig getOrCreateConfig(Long artistId) {
        WatermarkConfig config = watermarkConfigMapper.selectOne(
                new LambdaQueryWrapper<WatermarkConfig>()
                        .eq(WatermarkConfig::getArtistId, artistId)
                        .eq(WatermarkConfig::getDeleted, 0)
        );
        
        if (config == null) {
            config = createDefaultConfig(artistId);
        }
        
        return config;
    }
    
    private WatermarkConfig createDefaultConfig(Long artistId) {
        WatermarkConfig config = new WatermarkConfig();
        config.setArtistId(artistId);
        config.setWatermarkText("画师作品预览");
        config.setIncludeCustomerId(1);
        config.setIncludeTimestamp(1);
        config.setWatermarkPosition("bottom_right");
        config.setWatermarkOpacity(new BigDecimal("0.3"));
        config.setWatermarkColor("#FFFFFF");
        config.setPreviewResolutionScale(new BigDecimal("0.5"));
        
        watermarkConfigMapper.insert(config);
        return config;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public WatermarkConfig updateConfig(Long artistId, WatermarkConfig config) {
        WatermarkConfig existingConfig = getOrCreateConfig(artistId);
        
        if (config.getWatermarkText() != null) {
            existingConfig.setWatermarkText(config.getWatermarkText());
        }
        if (config.getIncludeCustomerId() != null) {
            existingConfig.setIncludeCustomerId(config.getIncludeCustomerId());
        }
        if (config.getIncludeTimestamp() != null) {
            existingConfig.setIncludeTimestamp(config.getIncludeTimestamp());
        }
        if (config.getWatermarkPosition() != null) {
            existingConfig.setWatermarkPosition(config.getWatermarkPosition());
        }
        if (config.getWatermarkOpacity() != null) {
            existingConfig.setWatermarkOpacity(config.getWatermarkOpacity());
        }
        if (config.getWatermarkColor() != null) {
            existingConfig.setWatermarkColor(config.getWatermarkColor());
        }
        if (config.getPreviewResolutionScale() != null) {
            existingConfig.setPreviewResolutionScale(config.getPreviewResolutionScale());
        }
        
        watermarkConfigMapper.updateById(existingConfig);
        return existingConfig;
    }
    
    @Override
    public String generateWatermarkedPreview(MultipartFile file, Long customerId, Long artistId) {
        try {
            WatermarkConfig config = getOrCreateConfig(artistId);
            
            byte[] fileContent = file.getOriginalFilename() != null && 
                    isImageFile(file.getOriginalFilename()) 
                    ? processImage(file.getBytes(), customerId, config) 
                    : processNonImage(file.getBytes(), customerId, config);
            
            String datePath = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String newFilename = IdUtil.simpleUUID() + "_watermarked." + getFileExtension(file.getOriginalFilename());
            
            String relativePath = "watermark/" + datePath + "/" + newFilename;
            String fullDir = uploadPath + File.separator + "watermark" + File.separator + datePath;
            
            File dir = new File(fullDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            Path destPath = Paths.get(fullDir, newFilename);
            Files.write(destPath, fileContent);
            
            log.info("生成带水印预览图：客户ID={}, 画师ID={}", customerId, artistId);
            
            return urlPrefix + relativePath;
        } catch (Exception e) {
            log.error("生成水印预览图失败", e);
            throw new RuntimeException("生成水印预览图失败: " + e.getMessage());
        }
    }
    
    @Override
    public String generateWatermarkedPreview(String originalFileUrl, Long customerId, Long artistId) {
        try {
            String relativePath = originalFileUrl.replace(urlPrefix, "");
            Path filePath = Paths.get(uploadPath, relativePath);
            
            if (!Files.exists(filePath)) {
                throw new IllegalArgumentException("原始文件不存在");
            }
            
            byte[] fileContent = Files.readAllBytes(filePath);
            String fileName = filePath.getFileName().toString();
            
            WatermarkConfig config = getOrCreateConfig(artistId);
            
            byte[] watermarkedContent = isImageFile(fileName) 
                    ? processImage(fileContent, customerId, config) 
                    : processNonImage(fileContent, customerId, config);
            
            String datePath = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String newFilename = IdUtil.simpleUUID() + "_watermarked." + getFileExtension(fileName);
            
            String newRelativePath = "watermark/" + datePath + "/" + newFilename;
            String fullDir = uploadPath + File.separator + "watermark" + File.separator + datePath;
            
            File dir = new File(fullDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            Path destPath = Paths.get(fullDir, newFilename);
            Files.write(destPath, watermarkedContent);
            
            log.info("生成带水印预览图：客户ID={}, 画师ID={}", customerId, artistId);
            
            return urlPrefix + newRelativePath;
        } catch (Exception e) {
            log.error("生成水印预览图失败", e);
            throw new RuntimeException("生成水印预览图失败: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] addDynamicWatermark(byte[] imageData, Long customerId, Long artistId,
                                        String watermarkText, String position,
                                        BigDecimal opacity, String color) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
            if (image == null) {
                return imageData;
            }
            
            int width = image.getWidth();
            int height = image.getHeight();
            
            BufferedImage watermarkedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = watermarkedImage.createGraphics();
            g2d.drawImage(image, 0, 0, null);
            
            float alpha = opacity != null ? opacity.floatValue() : 0.3f;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            
            Color watermarkColor = parseColor(color);
            g2d.setColor(watermarkColor);
            g2d.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, width / 30)));
            
            StringBuilder watermarkContent = new StringBuilder();
            if (watermarkText != null) {
                watermarkContent.append(watermarkText);
            }
            if (customerId != null) {
                if (watermarkContent.length() > 0) watermarkContent.append("\n");
                watermarkContent.append("客户ID: ").append(customerId);
            }
            if (artistId != null) {
                if (watermarkContent.length() > 0) watermarkContent.append("\n");
                watermarkContent.append("画师ID: ").append(artistId);
            }
            watermarkContent.append("\n").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            
            String[] lines = watermarkContent.toString().split("\n");
            FontMetrics metrics = g2d.getFontMetrics();
            int lineHeight = metrics.getHeight();
            
            int x = calculateX(position, width, metrics.stringWidth(lines[0]));
            int y = calculateY(position, height, lineHeight * lines.length);
            
            for (int i = 0; i < lines.length; i++) {
                g2d.drawString(lines[i], x, y + i * lineHeight);
            }
            
            g2d.dispose();
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(watermarkedImage, "png", baos);
            
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("添加动态水印失败", e);
            return imageData;
        }
    }
    
    private byte[] processImage(byte[] imageData, Long customerId, WatermarkConfig config) {
        byte[] resizedImage = resizeImage(imageData, config.getPreviewResolutionScale());
        
        return addDynamicWatermark(
                resizedImage,
                customerId,
                config.getArtistId(),
                config.getWatermarkText(),
                config.getWatermarkPosition(),
                config.getWatermarkOpacity(),
                config.getWatermarkColor()
        );
    }
    
    private byte[] resizeImage(byte[] imageData, BigDecimal scale) {
        if (scale == null || scale.compareTo(BigDecimal.ONE) >= 0) {
            return imageData;
        }
        
        try {
            BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageData));
            if (originalImage == null) {
                log.warn("无法读取图片，使用原始数据");
                return imageData;
            }
            
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            
            float scaleFloat = scale.floatValue();
            int newWidth = Math.max((int) (originalWidth * scaleFloat), 100);
            int newHeight = Math.max((int) (originalHeight * scaleFloat), 100);
            
            log.info("缩放图片：原始尺寸 {}x{}，缩放比例 {}，新尺寸 {}x{}", 
                    originalWidth, originalHeight, scale, newWidth, newHeight);
            
            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = resizedImage.createGraphics();
            
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2d.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g2d.dispose();
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(resizedImage, "png", baos);
            
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("缩放图片失败，使用原始数据：{}", e.getMessage());
            return imageData;
        }
    }
    
    private byte[] processNonImage(byte[] fileData, Long customerId, WatermarkConfig config) {
        log.warn("非图片文件暂不支持水印处理，返回原始文件");
        return fileData;
    }
    
    private boolean isImageFile(String fileName) {
        if (fileName == null) return false;
        String ext = getFileExtension(fileName).toLowerCase();
        return ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("gif") || ext.equals("bmp");
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null) return "png";
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "png";
    }
    
    private Color parseColor(String colorStr) {
        if (colorStr == null || !colorStr.startsWith("#")) {
            return Color.WHITE;
        }
        try {
            return Color.decode(colorStr);
        } catch (Exception e) {
            return Color.WHITE;
        }
    }
    
    private int calculateX(String position, int width, int textWidth) {
        switch (position != null ? position : "bottom_right") {
            case "top_left":
            case "bottom_left":
            case "center_left":
                return 20;
            case "top_right":
            case "bottom_right":
            case "center_right":
                return width - textWidth - 20;
            case "top_center":
            case "bottom_center":
            case "center":
                return (width - textWidth) / 2;
            default:
                return width - textWidth - 20;
        }
    }
    
    private int calculateY(String position, int height, int textHeight) {
        switch (position != null ? position : "bottom_right") {
            case "top_left":
            case "top_right":
            case "top_center":
                return 40;
            case "bottom_left":
            case "bottom_right":
            case "bottom_center":
                return height - textHeight - 20;
            case "center_left":
            case "center_right":
            case "center":
                return (height - textHeight) / 2;
            default:
                return height - textHeight - 20;
        }
    }
}
