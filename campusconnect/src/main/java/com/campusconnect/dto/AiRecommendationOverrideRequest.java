
package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class AiRecommendationOverrideRequest {

    @NotBlank
    @Pattern(regexp = "HOSTEL|ACADEMIC|INFRASTRUCTURE|TRANSPORT|OTHER")
    private String category;

    @NotBlank
    @Pattern(regexp = "HIGH|MEDIUM|LOW")
    private String priority;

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
}

