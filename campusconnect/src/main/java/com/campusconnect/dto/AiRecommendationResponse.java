
package com.campusconnect.dto;

import java.time.LocalDateTime;

public record AiRecommendationResponse(
        Long id,
        Long complaintId,
        String complaintTitle,
        String complaintDescription,
        String originalCategory,
        String originalPriority,
        String recommendedCategory,
        String recommendedPriority,
        Double confidence,
        String reason,
        String model,
        String status,
        Boolean needsReview,
        LocalDateTime createdAt,

        // Safety and privacy information
        Boolean safetyFlag,
        Boolean privacyFlag,
        String safetyReasons,
        String privacyReasons
) {
}
