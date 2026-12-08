package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class AssignmentRequest {
    @NotNull(message = "Staff ID is required")
    @Positive(message = "Staff ID must be positive")
    private Long assignedToUserId;

    @Size(max = 500,message = "Remarks cannot exceed 500 characters")
    private String remarks;

    public AssignmentRequest(){
    }

    public Long getAssignedToUserId() {
        return assignedToUserId;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setAssignedToUserId(Long assignedToUserId) {
        this.assignedToUserId = assignedToUserId;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
