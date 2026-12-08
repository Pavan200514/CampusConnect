package com.campusconnect.service;

import com.campusconnect.dto.KnowledgeAskResponse;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeService {

    private final AiKnowledgeClient aiKnowledgeClient;

    public KnowledgeService(AiKnowledgeClient aiKnowledgeClient) {
        this.aiKnowledgeClient = aiKnowledgeClient;
    }

    public KnowledgeAskResponse askQuestion(String question) {
        return aiKnowledgeClient.askQuestion(question);
    }
}