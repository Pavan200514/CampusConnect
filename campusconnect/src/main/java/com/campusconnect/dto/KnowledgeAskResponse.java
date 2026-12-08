package com.campusconnect.dto;

import java.util.List;

public record KnowledgeAskResponse(
        String answer,
        List<String> sources
) {
}