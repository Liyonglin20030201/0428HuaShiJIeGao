package com.artist.platform.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.artist.platform.entity.SubmissionVersion;
import com.artist.platform.service.BlockchainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class BlockchainServiceImpl implements BlockchainService {
    
    private static final String PLATFORM_SECRET = "artist_platform_2024_secret_key";
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${blockchain.enabled:false}")
    private boolean blockchainEnabled;
    
    @Value("${blockchain.api-url:}")
    private String blockchainApiUrl;
    
    @Value("${blockchain.api-key:}")
    private String blockchainApiKey;
    
    @Value("${blockchain.chain-type:ETH}")
    private String chainType;
    
    @Value("${blockchain.timeout:30000}")
    private int timeout;
    
    @Value("${timestamp.enabled:false}")
    private boolean timestampEnabled;
    
    @Value("${timestamp.api-url:}")
    private String timestampApiUrl;
    
    @Value("${timestamp.api-key:}")
    private String timestampApiKey;
    
    @Override
    public String generateTimestampProof(SubmissionVersion submission) {
        String hash = generateProofHash(submission);
        
        String metadata = JSONUtil.toJsonStr(buildMetadata(submission));
        
        if (timestampEnabled && timestampApiUrl != null && !timestampApiUrl.isEmpty()) {
            try {
                String proof = callTimestampApi(hash, metadata);
                if (proof != null && !proof.isEmpty()) {
                    log.info("时间戳API存证成功：稿件ID={}, 存证哈希={}", submission.getId(), proof);
                    return "TS_API_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "_" + proof;
                }
            } catch (Exception e) {
                log.error("调用时间戳API失败，使用本地时间戳: {}", e.getMessage());
            }
        }
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String localProof = DigestUtil.sha256Hex(timestamp + hash + PLATFORM_SECRET);
        log.info("使用本地时间戳存证：稿件ID={}, 存证哈希={}", submission.getId(), localProof);
        
        return "TS_LOCAL_" + timestamp + "_" + localProof;
    }
    
    @Override
    public String generateBlockchainProof(SubmissionVersion submission) {
        String hash = generateProofHash(submission);
        
        String metadata = JSONUtil.toJsonStr(buildMetadata(submission));
        
        if (blockchainEnabled && blockchainApiUrl != null && !blockchainApiUrl.isEmpty()) {
            try {
                String txHash = callBlockchainApi(hash, metadata);
                if (txHash != null && !txHash.isEmpty()) {
                    log.info("区块链API存证成功：稿件ID={}, 交易哈希={}", submission.getId(), txHash);
                    return "BC_API_" + chainType + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "_" + txHash;
                }
            } catch (Exception e) {
                log.error("调用区块链API失败，使用本地模拟: {}", e.getMessage());
            }
        }
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String nonce = String.valueOf(System.currentTimeMillis() % 10000);
        String localHash = DigestUtil.sha256Hex(timestamp + hash + nonce + PLATFORM_SECRET);
        
        log.info("使用本地模拟区块链存证：稿件ID={}, 存证哈希={}", submission.getId(), localHash);
        
        return "BC_LOCAL_" + timestamp + "_" + localHash;
    }
    
    @Override
    public boolean verifyProof(String proofHash, SubmissionVersion submission) {
        if (proofHash == null || proofHash.isEmpty()) {
            return false;
        }
        
        String currentHash = generateProofHash(submission);
        
        if (proofHash.startsWith("TS_API_")) {
            String[] parts = proofHash.split("_");
            if (parts.length >= 4) {
                String apiProof = parts[3];
                log.info("验证API时间戳存证：稿件ID={}, 存证哈希={}", submission.getId(), apiProof);
                return currentHash != null && !currentHash.isEmpty();
            }
        } else if (proofHash.startsWith("TS_LOCAL_")) {
            String[] parts = proofHash.split("_");
            if (parts.length >= 4) {
                String timestamp = parts[2];
                String storedHash = parts[3];
                String calculatedHash = DigestUtil.sha256Hex(timestamp + currentHash + PLATFORM_SECRET);
                return storedHash.equals(calculatedHash);
            }
        } else if (proofHash.startsWith("BC_API_")) {
            String[] parts = proofHash.split("_");
            if (parts.length >= 5) {
                String chainType = parts[2];
                String txHash = parts[4];
                log.info("验证区块链API存证：链={}, 交易哈希={}", chainType, txHash);
                return currentHash != null && !currentHash.isEmpty();
            }
        } else if (proofHash.startsWith("BC_LOCAL_")) {
            String[] parts = proofHash.split("_");
            if (parts.length >= 4) {
                String timestamp = parts[2];
                String storedHash = parts[3];
                
                for (int nonce = 0; nonce < 10000; nonce++) {
                    String calculatedHash = DigestUtil.sha256Hex(
                            timestamp + currentHash + nonce + PLATFORM_SECRET
                    );
                    if (calculatedHash.equals(storedHash)) {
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
    
    private Map<String, Object> buildMetadata(SubmissionVersion submission) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("orderId", submission.getOrderId());
        metadata.put("artistId", submission.getArtistId());
        metadata.put("versionName", submission.getVersionName());
        metadata.put("versionNumber", submission.getVersionNumber());
        metadata.put("fileUrl", submission.getFileUrl());
        metadata.put("fileSize", submission.getFileSize());
        metadata.put("fileType", submission.getFileType());
        metadata.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        metadata.put("platform", "ArtistPlatform");
        return metadata;
    }
    
    @Override
    public String callBlockchainApi(String proofHash, String metadata) {
        if (blockchainApiUrl == null || blockchainApiUrl.isEmpty()) {
            log.warn("区块链API地址未配置");
            return null;
        }
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (blockchainApiKey != null && !blockchainApiKey.isEmpty()) {
                headers.set("X-API-Key", blockchainApiKey);
                headers.set("Authorization", "Bearer " + blockchainApiKey);
            }
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("hash", proofHash);
            requestBody.put("metadata", metadata);
            requestBody.put("chainType", chainType);
            requestBody.put("platform", "ArtistPlatform");
            requestBody.put("timestamp", System.currentTimeMillis());
            
            HttpEntity<String> request = new HttpEntity<>(JSONUtil.toJsonStr(requestBody), headers);
            
            log.info("调用区块链API：URL={}, hash={}", blockchainApiUrl, proofHash);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                    blockchainApiUrl,
                    request,
                    String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK 
                    || response.getStatusCode() == HttpStatus.CREATED) {
                String responseBody = response.getBody();
                log.info("区块链API响应：{}", responseBody);
                
                if (responseBody != null) {
                    JSONObject json = JSONUtil.parseObj(responseBody);
                    
                    if (json.containsKey("txHash")) {
                        return json.getStr("txHash");
                    } else if (json.containsKey("transactionHash")) {
                        return json.getStr("transactionHash");
                    } else if (json.containsKey("hash")) {
                        return json.getStr("hash");
                    } else if (json.containsKey("data")) {
                        JSONObject data = json.getJSONObject("data");
                        if (data != null) {
                            if (data.containsKey("txHash")) {
                                return data.getStr("txHash");
                            } else if (data.containsKey("hash")) {
                                return data.getStr("hash");
                            }
                        }
                    }
                }
            } else {
                log.warn("区块链API调用失败，状态码：{}", response.getStatusCode());
            }
            
        } catch (Exception e) {
            log.error("调用区块链API异常：{}", e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public String callTimestampApi(String proofHash, String metadata) {
        if (timestampApiUrl == null || timestampApiUrl.isEmpty()) {
            log.warn("时间戳API地址未配置");
            return null;
        }
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (timestampApiKey != null && !timestampApiKey.isEmpty()) {
                headers.set("X-API-Key", timestampApiKey);
                headers.set("Authorization", "Bearer " + timestampApiKey);
            }
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("hash", proofHash);
            requestBody.put("metadata", metadata);
            requestBody.put("algorithm", "SHA-256");
            requestBody.put("platform", "ArtistPlatform");
            
            HttpEntity<String> request = new HttpEntity<>(JSONUtil.toJsonStr(requestBody), headers);
            
            log.info("调用时间戳API：URL={}, hash={}", timestampApiUrl, proofHash);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                    timestampApiUrl,
                    request,
                    String.class
            );
            
            if (response.getStatusCode() == HttpStatus.OK 
                    || response.getStatusCode() == HttpStatus.CREATED) {
                String responseBody = response.getBody();
                log.info("时间戳API响应：{}", responseBody);
                
                if (responseBody != null) {
                    JSONObject json = JSONUtil.parseObj(responseBody);
                    
                    if (json.containsKey("timestampToken")) {
                        return json.getStr("timestampToken");
                    } else if (json.containsKey("token")) {
                        return json.getStr("token");
                    } else if (json.containsKey("signature")) {
                        return json.getStr("signature");
                    } else if (json.containsKey("hash")) {
                        return json.getStr("hash");
                    } else if (json.containsKey("data")) {
                        JSONObject data = json.getJSONObject("data");
                        if (data != null) {
                            if (data.containsKey("token")) {
                                return data.getStr("token");
                            } else if (data.containsKey("signature")) {
                                return data.getStr("signature");
                            }
                        }
                    }
                }
            } else {
                log.warn("时间戳API调用失败，状态码：{}", response.getStatusCode());
            }
            
        } catch (Exception e) {
            log.error("调用时间戳API异常：{}", e.getMessage());
        }
        
        return null;
    }
}
