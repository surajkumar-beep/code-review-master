package com.codereview.github;

import com.codereview.common.exception.BusinessException;
import com.codereview.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Service
public class GithubOAuthService {

    private static final String AUTHORIZE_URL = "https://github.com/login/oauth/authorize";
    private static final String TOKEN_URL = "https://github.com/login/oauth/access_token";

    private final String clientId;
    private final String clientSecret;
    private final String frontendUrl;
    private final JwtService jwtService;
    private final RestClient restClient = RestClient.create();

    public GithubOAuthService(@Value("${GITHUB_CLIENT_ID:}") String clientId,
                              @Value("${GITHUB_CLIENT_SECRET:}") String clientSecret,
                              @Value("${FRONTEND_URL:http://localhost:5173}") String frontendUrl,
                              JwtService jwtService) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.frontendUrl = frontendUrl;
        this.jwtService = jwtService;
    }

    public String frontendUrl() {
        return frontendUrl;
    }

    public String callbackUrl() {
        return frontendUrl.startsWith("http://localhost")
                ? "http://localhost:8080/api/github/oauth/callback"
                : "https://code-review-master.onrender.com/api/github/oauth/callback";
    }

    public String authorizeUrl(String email) {
        String state = jwtService.generateToken(email);
        return UriComponentsBuilder.fromUriString(AUTHORIZE_URL)
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", callbackUrl())
                .queryParam("scope", "repo")
                .queryParam("state", state)
                .build()
                .toUriString();
    }

    public String emailFromState(String state) {
        try {
            return jwtService.extractEmail(state);
        } catch (RuntimeException ex) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "The GitHub connection link has expired. Try again.");
        }
    }

    public String exchangeCode(String code) {
        Map<String, Object> response = restClient.post()
                .uri(TOKEN_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "client_id", clientId,
                        "client_secret", clientSecret,
                        "code", code,
                        "redirect_uri", callbackUrl()))
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {});

        if (response == null || response.get("access_token") == null) {
            String reason = response == null ? "no response" : String.valueOf(response.get("error_description"));
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "GitHub did not return a token: " + reason);
        }
        return response.get("access_token").toString();
    }
}