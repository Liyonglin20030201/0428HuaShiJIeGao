package com.artist.platform.controller;

import com.artist.platform.common.Result;
import com.artist.platform.dto.RequirementDTO;
import com.artist.platform.entity.Requirement;
import com.artist.platform.security.UserDetailsImpl;
import com.artist.platform.service.RequirementService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/requirement")
public class RequirementController {
    
    @Autowired
    private RequirementService requirementService;
    
    @GetMapping("/public/list")
    public Result<Page<RequirementDTO>> getPublicRequirements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        Page<RequirementDTO> requirements = requirementService.getPublicRequirements(page, size, keyword, category);
        return Result.success(requirements, requirements.getTotal());
    }
    
    @GetMapping("/public/{id}")
    public Result<RequirementDTO> getPublicRequirement(@PathVariable Long id) {
        RequirementDTO requirement = requirementService.getRequirementById(id);
        return Result.success(requirement);
    }
    
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Page<RequirementDTO>> getMyRequirements(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<RequirementDTO> requirements = requirementService.getCustomerRequirements(userDetails.getId(), page, size);
        return Result.success(requirements, requirements.getTotal());
    }
    
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Requirement> createRequirement(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody RequirementDTO requirementDTO) {
        Requirement requirement = requirementService.createRequirement(userDetails.getId(), requirementDTO);
        return Result.success(requirement);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Requirement> updateRequirement(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody RequirementDTO requirementDTO) {
        Requirement requirement = requirementService.updateRequirement(id, userDetails.getId(), requirementDTO);
        return Result.success(requirement);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Void> deleteRequirement(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean deleted = requirementService.deleteRequirement(id, userDetails.getId());
        if (deleted) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
    
    @GetMapping("/{id}")
    public Result<RequirementDTO> getRequirement(@PathVariable Long id) {
        RequirementDTO requirement = requirementService.getRequirementById(id);
        return Result.success(requirement);
    }
    
    @PostMapping("/{requirementId}/select-quote/{quoteId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public Result<Void> selectQuote(
            @PathVariable Long requirementId,
            @PathVariable Long quoteId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        boolean success = requirementService.selectQuote(requirementId, quoteId, userDetails.getId());
        if (success) {
            return Result.success();
        }
        return Result.error("选择报价失败");
    }
}
