
package com.campusconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_recommendations")
public class AiRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false, unique = true)
    private Complaint complaint;

    @Column(name="original_category",length = 100)
    private String originalCategory;

    @Column(name="original_priority",length = 20)
    private String originalPriority;

    @Column(name = "recommended_category", nullable = false, length = 100)
    private String recommendedCategory;

    @Column(name = "recommended_priority", nullable = false, length = 20)
    private String recommendedPriority;

    @Column(nullable = false)
    private Double confidence;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(name = "needs_review", nullable = false)
    private Boolean needsReview = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="reviewed_by")
    private User reviewedBy;

    @Column(name="reviewed_at")
    private LocalDateTime reviewedAt;

    public Long getId() {
        return id;
    }

    public Complaint getComplaint() {
        return complaint;
    }

    public void setComplaint(Complaint complaint) {
        this.complaint = complaint;
    }

    public String getRecommendedCategory() {
        return recommendedCategory;
    }

    public void setRecommendedCategory(String recommendedCategory) {
        this.recommendedCategory = recommendedCategory;
    }

    public String getRecommendedPriority() {
        return recommendedPriority;
    }

    public void setRecommendedPriority(String recommendedPriority) {
        this.recommendedPriority = recommendedPriority;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getNeedsReview() {
        return needsReview;
    }

    public void setNeedsReview(Boolean needsReview) {
        this.needsReview = needsReview;
    }

    @Column(name="safety_flag",nullable = false)
    private Boolean safetyFlag=false;

    @Column(name="privacy_flag",nullable = false)
    private Boolean privacyFlag=false;

    @Column(name="safety_reasons",columnDefinition = "TEXT")
    private String safetyReasons;

    @Column(name="privacy_reasons",columnDefinition = "TEXT")
    private String privacyReasons;

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    public String getOriginalCategory() {
        return originalCategory;
    }

    public void setOriginalCategory(String originalCategory) {
        this.originalCategory = originalCategory;
    }

    public String getOriginalPriority() {
        return originalPriority;
    }

    public void setOriginalPriority(String originalPriority) {
        this.originalPriority = originalPriority;
    }
    public User getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(User reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public Boolean getSafetyFlag() {
        return safetyFlag;
    }

    public void setSafetyFlag(Boolean safetyFlag) {
        this.safetyFlag = safetyFlag;
    }

    public Boolean getPrivacyFlag() {
        return privacyFlag;
    }

    public void setPrivacyFlag(Boolean privacyFlag) {
        this.privacyFlag = privacyFlag;
    }

    public String getSafetyReasons() {
        return safetyReasons;
    }

    public void setSafetyReasons(String safetyReasons) {
        this.safetyReasons = safetyReasons;
    }

    public String getPrivacyReasons() {
        return privacyReasons;
    }

    public void setPrivacyReasons(String privacyReasons) {
        this.privacyReasons = privacyReasons;
    }
}

