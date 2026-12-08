
package com.campusconnect.service;

import com.campusconnect.dto.KnowledgeAskResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;
import java.util.Map;

@Service
public class AiKnowledgeClient {

    private final RestClient restClient;

    public AiKnowledgeClient(
            @Value("${ai.service.url}") String aiServiceUrl) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(300));

        this.restClient = RestClient.builder()
                .baseUrl(aiServiceUrl)
                .requestFactory(factory)
                .build();
    }

    public KnowledgeAskResponse askQuestion(String question) {

        Map<String, Object> requestBody = Map.of(
                "question", question
        );

        return restClient.post()
                .uri("/knowledge/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(KnowledgeAskResponse.class);
    }
}
