package com.campusconnect.controller;

import com.campusconnect.dto.KnowledgeAskRequest;
import com.campusconnect.dto.KnowledgeAskResponse;
import com.campusconnect.service.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping("/ask")
    @PreAuthorize("hasAnyRole('STUDENT', 'STAFF', 'ADMIN')")
    public KnowledgeAskResponse askQuestion(
            @Valid @RequestBody KnowledgeAskRequest request) {

        return knowledgeService.askQuestion(request.question());
    }
}
