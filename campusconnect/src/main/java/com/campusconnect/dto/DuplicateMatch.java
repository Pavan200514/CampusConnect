
package com.campusconnect.dto;

public record DuplicateMatch(
        Long complaint_id,
        String title,
        Double similarity
) {
}

