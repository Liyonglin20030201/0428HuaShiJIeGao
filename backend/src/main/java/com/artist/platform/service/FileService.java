package com.artist.platform.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    
    String uploadFile(MultipartFile file);
    
    String uploadFile(MultipartFile file, String subDir);
    
    byte[] getFile(String fileName);
    
    boolean deleteFile(String fileName);
}
