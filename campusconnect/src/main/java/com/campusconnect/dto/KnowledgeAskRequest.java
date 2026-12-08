package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KnowledgeAskRequest(

        @NotBlank(message = "Question cannot be empty")
        @Size(min = 5, max = 2000,
                message = "Question must be between 5 and 2000 characters")
        String question

) {
}
