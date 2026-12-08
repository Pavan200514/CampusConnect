
package com.campusconnect.dto;

public class StaffRecommendationResponse {

    private Long complaintId;
    private String category;
    private Long recommendedStaffId;
    private String recommendedStaffName;
    private Long workload;
    private String reason;

    public StaffRecommendationResponse(
            Long complaintId,
            String category,
            Long recommendedStaffId,
            String recommendedStaffName,
            Long workload,
            String reason) {

        this.complaintId = complaintId;
        this.category = category;
        this.recommendedStaffId = recommendedStaffId;
        this.recommendedStaffName = recommendedStaffName;
        this.workload = workload;
        this.reason = reason;
    }

    public Long getComplaintId() {
        return complaintId;
    }

    public String getCategory() {
        return category;
    }

    public Long getRecommendedStaffId() {
        return recommendedStaffId;
    }

    public String getRecommendedStaffName() {
        return recommendedStaffName;
    }

    public Long getWorkload() {
        return workload;
    }

    public String getReason() {
        return reason;
    }
}

