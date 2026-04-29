package com.artist.platform.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.artist.platform.entity.SubmissionVersion;
import com.artist.platform.service.BlockchainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class BlockchainServiceImpl implements BlockchainService {
    
    private static final String PLATFORM_SECRET = "artist_platform_2024_secret_key";
    
    @Override
    public String generateTimestampProof(SubmissionVersion submission) {
        String hash = generateProofHash(submission);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String proof = "TS_" + timestamp + "_" + hash;
        
        log.info("生成时间戳存证：稿件ID={}, 存证哈希={}", submission.getId(), proof);
        
        return proof;
    }
    
    @Override
    public String generateBlockchainProof(SubmissionVersion submission) {
        String hash = generateProofHash(submission);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String nonce = String.valueOf(System.currentTimeMillis() % 10000);
        
        String blockchainHash = DigestUtil.sha256Hex(
                timestamp + hash + nonce + PLATFORM_SECRET
        );
        
        String proof = "BC_" + timestamp + "_" + blockchainHash;
        
        log.info("生成区块链存证：稿件ID={}, 存证哈希={}", submission.getId(), proof);
        
        return proof;
    }
    
    @Override
    public boolean verifyProof(String proofHash, SubmissionVersion submission) {
        if (proofHash == null || proofHash.isEmpty()) {
            return false;
        }
        
        String currentHash = generateProofHash(submission);
        
        if (proofHash.startsWith("TS_")) {
            String[] parts = proofHash.split("_");
            if (parts.length >= 3) {
                String storedHash = parts[2];
                return currentHash.equals(storedHash);
            }
        } else if (proofHash.startsWith("BC_")) {
            String[] parts = proofHash.split("_");
            if (parts.length >= 3) {
                String timestamp = parts[1];
                String storedBlockchainHash = parts[2];
                
                for (int nonce = 0; nonce < 10000; nonce++) {
                    String calculatedHash = DigestUtil.sha256Hex(
                            timestamp + currentHash + nonce + PLATFORM_SECRET
                    );
                    if (calculatedHash.equals(storedBlockchainHash)) {
                        return true;
                    }
                }
            }
        }
        
        return false;
    }
    
    @Override
    public String generateProofHash(SubmissionVersion submission) {
        StringBuilder content = new StringBuilder();
        
        if (submission.getOrderId() != null) {
            content.append("orderId:").append(submission.getOrderId()).append(";");
        }
        if (submission.getArtistId() != null) {
            content.append("artistId:").append(submission.getArtistId()).append(";");
        }
        if (submission.getVersionName() != null) {
            content.append("versionName:").append(submission.getVersionName()).append(";");
        }
        if (submission.getVersionNumber() != null) {
            content.append("versionNumber:").append(submission.getVersionNumber()).append(";");
        }
        if (submission.getFileUrl() != null) {
            content.append("fileUrl:").append(submission.getFileUrl()).append(";");
        }
        if (submission.getFileSize() != null) {
            content.append("fileSize:").append(submission.getFileSize()).append(";");
        }
        if (submission.getCreateTime() != null) {
            content.append("createTime:").append(submission.getCreateTime()).append(";");
        }
        
        content.append("secret:").append(PLATFORM_SECRET);
        
        return DigestUtil.sha256Hex(content.toString());
    }
}
