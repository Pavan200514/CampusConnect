
package com.campusconnect.dto;

import java.util.List;

public class TriageResponse {

    private String category;
    private String priority;
    private double confidence;
    private String reason;
    private boolean needs_review;
    private boolean failed;
    private String model;

    // Safety and privacy information
    private boolean safety_flag;
    private boolean privacy_flag;
    private List<String> safety_reasons;
    private List<String> privacy_reasons;

    public TriageResponse() {
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isNeeds_review() {
        return needs_review;
    }

    public void setNeeds_review(boolean needs_review) {
        this.needs_review = needs_review;
    }

    public boolean isFailed() {
        return failed;
    }

    public void setFailed(boolean failed) {
        this.failed = failed;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public boolean isSafety_flag() {
        return safety_flag;
    }

    public void setSafety_flag(boolean safety_flag) {
        this.safety_flag = safety_flag;
    }

    public boolean isPrivacy_flag() {
        return privacy_flag;
    }

    public void setPrivacy_flag(boolean privacy_flag) {
        this.privacy_flag = privacy_flag;
    }

    public List<String> getSafety_reasons() {
        return safety_reasons;
    }

    public void setSafety_reasons(List<String> safety_reasons) {
        this.safety_reasons = safety_reasons;
    }

    public List<String> getPrivacy_reasons() {
        return privacy_reasons;
    }

    public void setPrivacy_reasons(List<String> privacy_reasons) {
        this.privacy_reasons = privacy_reasons;
    }
}
