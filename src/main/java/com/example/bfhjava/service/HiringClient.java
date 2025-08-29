package com.example.bfhjava.service;

import com.example.bfhjava.model.GenerateWebhookRequest;
import com.example.bfhjava.model.GenerateWebhookResponse;
import com.example.bfhjava.model.SubmissionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class HiringClient {
    private static final Logger log = LoggerFactory.getLogger(HiringClient.class);

    private final WebClient webClient;
    private final String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private final String fallbackSubmitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    public HiringClient(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public Mono<GenerateWebhookResponse> generateWebhook(GenerateWebhookRequest req) {
        return webClient.post()
                .uri(generateUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class);
    }

    public Mono<String> submitFinalQuery(String webhookUrl, String accessToken, SubmissionRequest body) {
        String url = (webhookUrl == null || webhookUrl.isBlank()) ? fallbackSubmitUrl : webhookUrl;
        return webClient.post()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, accessToken) // Spec requires raw JWT in Authorization
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class);
    }
}