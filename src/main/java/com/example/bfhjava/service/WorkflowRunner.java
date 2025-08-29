package com.example.bfhjava.service;

import com.example.bfhjava.model.GenerateWebhookRequest;
import com.example.bfhjava.model.GenerateWebhookResponse;
import com.example.bfhjava.model.Solution;
import com.example.bfhjava.model.SubmissionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class WorkflowRunner {
    private static final Logger log = LoggerFactory.getLogger(WorkflowRunner.class);

    @Value("${app.name}") private String name;
    @Value("${app.regNo}") private String regNo;
    @Value("${app.email}") private String email;
    @Value("${app.finalQuery}") private String finalQuery;

    private final HiringClient client;
    private final SolutionRepository repo;

    public WorkflowRunner(HiringClient client, SolutionRepository repo) {
        this.client = client;
        this.repo = repo;
    }

    public void execute() {
        log.info("Starting workflow for {} / {}", name, regNo);
        GenerateWebhookRequest req = new GenerateWebhookRequest(name, regNo, email);

        // Decide question based on last two digits
        String digits = regNo.replaceAll("\\D", "");
        int lastTwo = 0;
        if (!digits.isEmpty()) {
            String last = digits.length() >= 2 ? digits.substring(digits.length()-2) : digits;
            try { lastTwo = Integer.parseInt(last); } catch (NumberFormatException e) { lastTwo = 0; }
        }
        String type = (lastTwo % 2 == 0) ? "EVEN" : "ODD";
        log.info("Derived question type from regNo '{}': {} (lastTwo={})", regNo, type, lastTwo);
        log.info("ODD -> Question 1 link; EVEN -> Question 2 link. Check the PDF spec for the exact URLs.");

        // Kick off flow
        client.generateWebhook(req)
                .flatMap((GenerateWebhookResponse resp) -> {
                    String webhook = resp.getWebhook();
                    String token = resp.getAccessToken();
                    log.info("Received webhook URL: {}", webhook);
                    log.info("Received access token (JWT): {}...", (token == null ? "null" : token.substring(0, Math.min(12, token.length()))));

                    // Persist locally
                    Solution s = new Solution();
                    s.setRegNo(regNo);
                    s.setQuestionType(type);
                    s.setFinalQuery(finalQuery);
                    repo.save(s);
                    log.info("Saved solution locally with ID {}", s.getId());

                    // Submit
                    SubmissionRequest body = new SubmissionRequest(finalQuery);
                    return client.submitFinalQuery(webhook, token, body);
                })
                .doOnError(err -> log.error("Workflow failed: {}", err.toString(), err))
                .doOnSuccess(resp -> log.info("Submission response: {}", resp))
                .block(); // block because we run from CLI at startup
    }
}