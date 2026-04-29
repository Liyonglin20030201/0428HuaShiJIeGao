package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {
    
    @Autowired
    private FileService fileService;
    
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadFile(file);
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("name", file.getOriginalFilename());
        return Result.success(result);
    }
    
    @PostMapping("/upload/multiple")
    public Result<List<Map<String, String>>> uploadMultipleFiles(@RequestParam("files") MultipartFile[] files) {
        List<Map<String, String>> results = new ArrayList<>();
        for (MultipartFile file : files) {
            String url = fileService.uploadFile(file);
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("name", file.getOriginalFilename());
            results.add(result);
        }
        return Result.success(results);
    }
    
    @PostMapping("/upload/portfolio")
    public Result<Map<String, String>> uploadPortfolioFile(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadFile(file, "portfolio");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("name", file.getOriginalFilename());
        return Result.success(result);
    }
    
    @PostMapping("/upload/requirement")
    public Result<Map<String, String>> uploadRequirementFile(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadFile(file, "requirement");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("name", file.getOriginalFilename());
        return Result.success(result);
    }
    
    @PostMapping("/upload/submission")
    public Result<Map<String, String>> uploadSubmissionFile(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadFile(file, "submission");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("name", file.getOriginalFilename());
        return Result.success(result);
    }
    
    @PostMapping("/upload/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileService.uploadFile(file, "avatar");
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("name", file.getOriginalFilename());
        return Result.success(result);
    }
}
