package com.codereview.analysis;

import com.codereview.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Component
public class AiReviewClient {

    private static final String PROMPT = "You are reviewing code added in a pull request. "
            + "List the most important bugs, security risks, and readability problems as short bullet points, "
            + "mentioning the file and line when you can. If the code looks fine, say so in one sentence.";

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.groq.com/openai/v1")
            .build();
    private final boolean enabled;
    private final String apiKey;
    private final String model;

    public AiReviewClient(@Value("${app.ai.enabled:false}") boolean enabled,
                          @Value("${app.ai.api-key:}") String apiKey,
                          @Value("${app.ai.model:llama-3.3-70b-versatile}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.enabled = enabled && !apiKey.isBlank();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String review(String code) {
        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", 1024,
                "messages", List.of(
                        Map.of("role", "system", "content", PROMPT),
                        Map.of("role", "user", "content", code)));
        try {
            ChatResponse response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(ChatResponse.class);
            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new BusinessException(HttpStatus.BAD_GATEWAY, "AI service returned an empty response");
            }
            Message message = response.choices().get(0).message();
            if (message == null || message.content() == null) {
                throw new BusinessException(HttpStatus.BAD_GATEWAY, "AI service returned an empty response");
            }
            return message.content();
        } catch (RestClientException ex) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "AI service did not respond");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ChatResponse(List<Choice> choices) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Choice(Message message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record Message(String role, String content) {
    }
}