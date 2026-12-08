package com.campusconnect.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;
import java.util.Map;

@Service
public class AiSummarizationClient {

    private final RestClient restClient;

    public AiSummarizationClient(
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

    public String summarizeComplaint(String complaintText) {

        Map<String, String> requestBody = Map.of(
                "complaint_text", complaintText
        );

        Map<String, Object> response = restClient.post()
                .uri("/complaints/summarize")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (response == null || response.get("summary") == null) {
            throw new IllegalStateException(
                    "AI service returned an empty summary"
            );
        }

        return response.get("summary").toString();
    }
}
