
package com.campusconnect.service;

import com.campusconnect.dto.TriageResponse;
import com.campusconnect.entity.AiRecommendation;
import com.campusconnect.entity.Complaint;
import com.campusconnect.repository.AiRecommendationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import com.campusconnect.dto.AiRecommendationResponse;
import java.util.List;
import com.campusconnect.dto.AiRecommendationOverrideRequest;
import com.campusconnect.entity.User;
import com.campusconnect.repository.UserRepository;

@Service
public class AiRecommendationService {

    private final AiTriageClient aiTriageClient;
    private final AiRecommendationRepository recommendationRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public AiRecommendationService(
            AiTriageClient aiTriageClient,
            AiRecommendationRepository recommendationRepository,
            UserRepository userRepository,
            AuditLogService auditLogService,
            NotificationService notificationService) {

        this.aiTriageClient = aiTriageClient;
        this.recommendationRepository = recommendationRepository;
        this.userRepository=userRepository;
        this.auditLogService=auditLogService;
        this.notificationService=notificationService;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AiRecommendation analyzeComplaint(Complaint complaint) {

        // Get AI prediction from Python
        TriageResponse result =
                aiTriageClient.classifyComplaint(complaint.getDescription());

        // Create database entity
        AiRecommendation recommendation = new AiRecommendation();

        recommendation.setComplaint(complaint);
        recommendation.setOriginalCategory(complaint.getCategory());
        recommendation.setOriginalPriority(complaint.getPriority());
        recommendation.setRecommendedCategory(result.getCategory());
        recommendation.setRecommendedPriority(result.getPriority());
        recommendation.setConfidence(result.getConfidence());
        recommendation.setReason(result.getReason());
        recommendation.setModel(result.getModel());
        // Store safety and privacy flags
        recommendation.setSafetyFlag(result.isSafety_flag());
        recommendation.setPrivacyFlag(result.isPrivacy_flag());

        // Store detected reasons
        recommendation.setSafetyReasons(
                result.getSafety_reasons() != null
                        ? String.join(", ", result.getSafety_reasons())
                        : null
        );

        recommendation.setPrivacyReasons(
                result.getPrivacy_reasons() != null
                        ? String.join(", ", result.getPrivacy_reasons())
                        : null
        );

        // Safety or privacy flags always require human review
        recommendation.setNeedsReview(
                result.isNeeds_review()
                        || result.isSafety_flag()
                        || result.isPrivacy_flag()
        );

        recommendation.setStatus("PENDING");

        AiRecommendation savedRecommendation =
                recommendationRepository.save(recommendation);

        if (savedRecommendation.getSafetyFlag()
                || savedRecommendation.getPrivacyFlag()) {

            notifyAdminsOfRisk(savedRecommendation);
        }

        return savedRecommendation;
    }
    public List<AiRecommendationResponse> getPendingRecommendations() {

        return recommendationRepository
                .findAllPendingRecommendations()
                .stream()
                .map(recommendation -> {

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
                })
                .toList();
    }

    @Transactional
    public AiRecommendation acceptRecommendation(
            Long recommendationId,
            String adminEmail) {

        AiRecommendation recommendation =
                recommendationRepository.findById(recommendationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "AI recommendation not found"));

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!"ADMIN".equals(admin.getRole())) {
            throw new IllegalArgumentException(
                    "Only admin can accept AI recommendations");
        }

        if (!"PENDING".equals(recommendation.getStatus())) {
            throw new IllegalArgumentException(
                    "Recommendation has already been reviewed");
        }

        Complaint complaint = recommendation.getComplaint();

        String oldValue = complaint.getCategory()
                + " / " + complaint.getPriority();

        String newValue = recommendation.getRecommendedCategory()
                + " / " + recommendation.getRecommendedPriority();

        complaint.setCategory(recommendation.getRecommendedCategory());
        complaint.setPriority(recommendation.getRecommendedPriority());

        recommendation.setStatus("ACCEPTED");
        recommendation.setReviewedBy(admin);
        recommendation.setReviewedAt(java.time.LocalDateTime.now());

        auditLogService.logAction(
                admin,
                "COMPLAINT",
                complaint.getId(),
                "AI_RECOMMENDATION_ACCEPTED",
                oldValue,
                newValue
        );

        return recommendationRepository.save(recommendation);
    }


    @Transactional
    public AiRecommendation overrideRecommendation(
            Long recommendationId,
            AiRecommendationOverrideRequest request,
            String adminEmail) {

        AiRecommendation recommendation =
                recommendationRepository.findById(recommendationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "AI recommendation not found"));

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!"ADMIN".equals(admin.getRole())) {
            throw new IllegalArgumentException(
                    "Only admin can override AI recommendations");
        }

        if (!"PENDING".equals(recommendation.getStatus())) {
            throw new IllegalArgumentException(
                    "Recommendation has already been reviewed");
        }

        Complaint complaint = recommendation.getComplaint();

        String oldValue = complaint.getCategory()
                + " / " + complaint.getPriority();

        String newValue = request.getCategory()
                + " / " + request.getPriority();

        complaint.setCategory(request.getCategory());
        complaint.setPriority(request.getPriority());

        recommendation.setStatus("OVERRIDDEN");
        recommendation.setReviewedBy(admin);
        recommendation.setReviewedAt(java.time.LocalDateTime.now());

        auditLogService.logAction(
                admin,
                "COMPLAINT",
                complaint.getId(),
                "AI_RECOMMENDATION_OVERRIDDEN",
                oldValue,
                newValue
        );

        return recommendationRepository.save(recommendation);
    }
    private void notifyAdminsOfRisk(AiRecommendation recommendation) {

        List<User> admins = userRepository.findByRole("ADMIN");

        String title = "AI Safety/Privacy Alert";

        String message = "Complaint #"
                + recommendation.getComplaint().getId()
                + " has been flagged for human review. ";

        if (Boolean.TRUE.equals(recommendation.getSafetyFlag())) {
            message += "Safety indicators: "
                    + recommendation.getSafetyReasons() + ". ";
        }

        if (Boolean.TRUE.equals(recommendation.getPrivacyFlag())) {
            message += "Privacy indicators: "
                    + recommendation.getPrivacyReasons() + ". ";
        }

        message += "Please review this complaint in CampusConnect.";

        for (User admin : admins) {
            notificationService.sendNotification(
                    admin,
                    title,
                    message,
                    "SAFETY_ALERT"
            );
        }
    }

}
