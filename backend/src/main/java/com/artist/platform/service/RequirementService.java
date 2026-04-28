package com.artist.platform.service;

import com.artist.platform.dto.RequirementDTO;
import com.artist.platform.entity.Requirement;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface RequirementService {
    
    Requirement createRequirement(Long customerId, RequirementDTO requirementDTO);
    
    Requirement updateRequirement(Long requirementId, Long customerId, RequirementDTO requirementDTO);
    
    boolean deleteRequirement(Long requirementId, Long customerId);
    
    RequirementDTO getRequirementById(Long requirementId);
    
    Page<RequirementDTO> getPublicRequirements(int page, int size, String keyword, String category);
    
    Page<RequirementDTO> getCustomerRequirements(Long customerId, int page, int size);
    
    boolean selectQuote(Long requirementId, Long quoteId, Long customerId);
}
