package com.campusconnect.dto;

import java.util.List;

public record DuplicateCheckResponse(
        List<DuplicateMatch> duplicates,
        String message
) {
}