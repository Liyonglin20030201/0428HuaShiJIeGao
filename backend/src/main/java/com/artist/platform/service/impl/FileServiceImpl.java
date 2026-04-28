package com.artist.platform.service.impl;

import com.artist.platform.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
public class FileServiceImpl implements FileService {
    
    @Value("${file.upload.path}")
    private String uploadPath;
    
    @Value("${file.url-prefix}")
    private String urlPrefix;
    
    @Override
    public String uploadFile(MultipartFile file) {
        return uploadFile(file, null);
    }
    
    @Override
    public String uploadFile(MultipartFile file, String subDir) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        String originalFilename = file.getOriginalFilename();
        String extension = StringUtils.getFilenameExtension(originalFilename);
        String newFilename = UUID.randomUUID().toString().replace("-", "") + 
                (extension != null ? "." + extension : "");
        
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fullDir = uploadPath;
        if (subDir != null && !subDir.isEmpty()) {
            fullDir = fullDir + File.separator + subDir;
        }
        fullDir = fullDir + File.separator + datePath;
        
        File dir = new File(fullDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        String relativePath = (subDir != null ? subDir + "/" : "") + datePath + "/" + newFilename;
        File destFile = new File(fullDir, newFilename);
        
        try {
            file.transferTo(destFile);
            log.info("文件上传成功: {}", relativePath);
            return urlPrefix + relativePath;
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage());
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public byte[] getFile(String fileName) {
        try {
            Path filePath = Paths.get(uploadPath, fileName);
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("读取文件失败: {}", e.getMessage());
            return null;
        }
    }
    
    @Override
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = Paths.get(uploadPath, fileName);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.error("删除文件失败: {}", e.getMessage());
            return false;
        }
    }
}
