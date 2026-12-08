
package com.campusconnect.controller;

import com.campusconnect.dto.AiRecommendationResponse;
import com.campusconnect.dto.AiRecommendationOverrideRequest;
import com.campusconnect.entity.AiRecommendation;
import com.campusconnect.entity.Complaint;
import com.campusconnect.service.AiRecommendationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/ai-recommendations")
@SecurityRequirement(name = "bearerAuth")
public class AiRecommendationController {

    private final AiRecommendationService aiRecommendationService;

    public AiRecommendationController(
            AiRecommendationService aiRecommendationService) {

        this.aiRecommendationService = aiRecommendationService;
    }

    // View pending recommendations
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public List<AiRecommendationResponse> getPendingRecommendations() {

        return aiRecommendationService.getPendingRecommendations();
    }

    // Accept AI recommendation
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('ADMIN')")
    public AiRecommendationResponse acceptRecommendation(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        AiRecommendation recommendation =
                aiRecommendationService.acceptRecommendation(
                        id, userDetails.getUsername());

        return convertToResponse(recommendation);
    }

    // Override AI recommendation
    @PutMapping("/{id}/override")
    @PreAuthorize("hasRole('ADMIN')")
    public AiRecommendationResponse overrideRecommendation(
            @PathVariable Long id,
            @Valid @RequestBody AiRecommendationOverrideRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        AiRecommendation recommendation =
                aiRecommendationService.overrideRecommendation(
                        id, request, userDetails.getUsername());

        return convertToResponse(recommendation);
    }

    // Convert entity into response DTO
    private AiRecommendationResponse convertToResponse(
            AiRecommendation recommendation) {

        Complaint complaint = recommendation.getComplaint();

        return new AiRecommendationResponse(
                recommendation.getId(),
                complaint.getId(),
                complaint.getTitle(),
                complaint.getDescription(),
                recommendation.getOriginalCategory(),
                recommendation.getOriginalPriority(),
                recommendation.getRecommendedCategory(),
                recommendation.getRecommendedPriority(),
                recommendation.getConfidence(),
                recommendation.getReason(),
                recommendation.getModel(),
                recommendation.getStatus(),
                recommendation.getNeedsReview(),
                recommendation.getCreatedAt(),
                recommendation.getSafetyFlag(),
                recommendation.getPrivacyFlag(),
                recommendation.getSafetyReasons(),
                recommendation.getPrivacyReasons()
        );
    }
}
