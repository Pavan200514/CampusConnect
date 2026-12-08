
package com.campusconnect.service;

import com.campusconnect.dto.DuplicateCandidate;
import com.campusconnect.dto.DuplicateCheckResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class AiDuplicateClient {

    private final RestClient restClient;

    public AiDuplicateClient(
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

    public DuplicateCheckResponse checkDuplicates(
            String complaintText,
            List<DuplicateCandidate> candidates) {

        try {
            Map<String, Object> requestBody = Map.of(
                    "complaint_text", complaintText,
                    "candidates", candidates
            );

            return restClient.post()
                    .uri("/duplicates/check")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(DuplicateCheckResponse.class);

        } catch (RestClientException error) {

            System.err.println(
                    "AI duplicate service unavailable: "
                            + error.getMessage()
            );

            return new DuplicateCheckResponse(
                    List.of(),
                    "Duplicate detection temporarily unavailable. "
                            + "Please continue with caution."
            );
        }
    }
}
