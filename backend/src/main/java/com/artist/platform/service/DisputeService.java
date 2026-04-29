package com.artist.platform.service;

import com.artist.platform.entity.Blacklist;
import com.artist.platform.entity.Dispute;
import com.artist.platform.entity.DisputeEvidence;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.math.BigDecimal;
import java.util.List;

public interface DisputeService {
    
    Dispute initiateDispute(Long initiatorId, String initiatorType, Long orderId,
                             String title, String description, String disputeType,
                             List<String> evidenceUrls);
    
    Dispute getDisputeById(Long disputeId, Long userId);
    
    Page<Dispute> getUserDisputes(Long userId, int page, int size);
    
    Page<Dispute> getAdminDisputes(String status, int page, int size);
    
    Dispute assignDispute(Long disputeId, Long adminId);
    
    Dispute resolveDispute(Long disputeId, Long adminId, String processContent,
                            String result, BigDecimal refundAmount,
                            Integer deductCreditInitiator, Integer deductCreditRespondent,
                            Integer addToBlacklistInitiator, Integer addToBlacklistRespondent,
                            String blacklistReason);
    
    DisputeEvidence addEvidence(Long disputeId, Long userId, String evidenceType,
                                  Long relatedId, String description, String fileUrl);
    
    List<DisputeEvidence> getDisputeEvidences(Long disputeId);
    
    boolean isUserBlacklisted(Long userId);
    
    Blacklist getBlacklistRecord(Long userId);
    
    Page<Blacklist> getBlacklistRecords(int page, int size);
    
    boolean removeFromBlacklist(Long blacklistId, Long adminId);
}
