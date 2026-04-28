package com.artist.platform.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SubmissionDTO {
    
    private Long id;
    
    private Long orderId;
    
    private Long artistId;
    
    private Integer version;
    
    private String description;
    
    private List<String> previewImages;
    
    private List<String> sourceFiles;
    
    private Integer isAccepted;
    
    private LocalDateTime createTime;
}
