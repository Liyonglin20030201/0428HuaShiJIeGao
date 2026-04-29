package com.artist.platform.service;

import com.artist.platform.entity.Draft;
import com.artist.platform.entity.DraftAnnotation;
import com.artist.platform.entity.PreviewShare;
import com.artist.platform.entity.SubmissionVersion;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DraftService {
    
    Draft createDraft(Long artistId, Long orderId, String title, String versionName, 
                       String content, MultipartFile file, Long parentId);
    
    Draft updateDraft(Long draftId, Long artistId, String title, String content, MultipartFile file);
    
    boolean deleteDraft(Long draftId, Long artistId);
    
    Draft getDraftById(Long draftId, Long artistId);
    
    Page<Draft> getArtistDrafts(Long artistId, Long orderId, int page, int size);
    
    List<Draft> getDraftVersions(Long draftId, Long artistId);
    
    PreviewShare generatePreviewShare(Long draftId, Long artistId, Long orderId, 
                                       Integer expireHours, Boolean watermarkEnabled);
    
    PreviewShare getPreviewShareByToken(String shareToken, Long customerId);
    
    DraftAnnotation addAnnotation(Long shareId, Long customerId, String annotationText,
                                    java.math.BigDecimal positionX, java.math.BigDecimal positionY,
                                    String color, Integer pageNumber);
    
    boolean resolveAnnotation(Long annotationId, Long artistId);
    
    List<DraftAnnotation> getDraftAnnotations(Long draftId);
    
    SubmissionVersion submitFinalVersion(Long orderId, Long artistId, String versionName,
                                          String description, MultipartFile file, String thumbnailUrl);
    
    Page<SubmissionVersion> getOrderSubmissions(Long orderId, int page, int size);
    
    SubmissionVersion getSubmissionById(Long submissionId, Long userId);
    
    boolean isDownloadAllowed(Long submissionId, Long userId);
}
