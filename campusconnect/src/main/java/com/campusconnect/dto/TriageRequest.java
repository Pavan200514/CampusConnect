
package com.campusconnect.dto;

public class TriageRequest {

    private String complaint_text;

    public TriageRequest() {
    }

    public TriageRequest(String complaint_text) {
        this.complaint_text = complaint_text;
    }

    public String getComplaint_text() {
        return complaint_text;
    }

    public void setComplaint_text(String complaint_text) {
        this.complaint_text = complaint_text;
    }
}

