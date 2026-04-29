package com.artist.platform.service;

import com.artist.platform.entity.SubmissionVersion;

public interface BlockchainService {
    
    String generateTimestampProof(SubmissionVersion submission);
    
    String generateBlockchainProof(SubmissionVersion submission);
    
    boolean verifyProof(String proofHash, SubmissionVersion submission);
    
    String generateProofHash(SubmissionVersion submission);
}
