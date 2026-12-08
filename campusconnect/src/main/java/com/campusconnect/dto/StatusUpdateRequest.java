package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class StatusUpdateRequest {

    @NotBlank(message = "Status is required")
    @Pattern(
            regexp = "SUBMITTED|ASSIGNED|IN_PROGRESS|RESOLVED|CLOSED",
            message = "Invalid complaint status"
    )
    private String status;

    @Size(max = 500,message = "Remarks cannot exceed 500 characters")
    private String remarks;

    public StatusUpdateRequest(){
    }

    public String getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
