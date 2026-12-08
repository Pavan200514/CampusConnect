
package com.campusconnect.service;

import com.campusconnect.dto.TriageRequest;
import com.campusconnect.dto.TriageResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Service
public class AiTriageClient {

    private final RestClient restClient;

    public AiTriageClient(
            @Value("${ai.service.url}") String aiServiceUrl) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(120));

        this.restClient = RestClient.builder()
                .baseUrl(aiServiceUrl)
                .requestFactory(factory)
                .build();
    }

    public TriageResponse classifyComplaint(String complaintText) {

        try {
            return restClient.post()
                    .uri("/triage")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new TriageRequest(complaintText))
                    .retrieve()
                    .body(TriageResponse.class);

        } catch (RestClientException error) {
            System.err.println(
                    "AI service unavailable: " + error.getMessage()
            );

            return createFallbackResponse();
        }
    }

    private TriageResponse createFallbackResponse() {

        TriageResponse response = new TriageResponse();

        response.setCategory("OTHER");
        response.setPriority("MEDIUM");
        response.setConfidence(0.0);
        response.setReason("AI service unavailable. Human review required.");
        response.setNeeds_review(true);
        response.setFailed(true);
        response.setModel("unavailable");

        return response;
    }
}
