
package com.campusconnect.event;

import com.campusconnect.entity.Complaint;

public record ComplaintSubmittedEvent(Complaint complaint) {
}
