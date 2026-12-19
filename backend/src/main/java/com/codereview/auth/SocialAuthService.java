package com.codereview.auth;

import com.codereview.common.exception.BusinessException;
import com.codereview.security.JwtService;
import com.codereview.user.User;
import com.codereview.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class SocialAuthService {

    private static final String GOOGLE_AUTHORIZE = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String GOOGLE_TOKEN = "https://oauth2.googleapis.com/token";
    private static final String GOOGLE_USERINFO = "https://openidconnect.googleapis.com/v1/userinfo";
    private static final String GITHUB_AUTHORIZE = "https://github.com/login/oauth/authorize";
    private static final String GITHUB_TOKEN = "https://github.com/login/oauth/access_token";
    private static final String GITHUB_USER = "https://api.github.com/user";
    private static final String GITHUB_EMAILS = "https://api.github.com/user/emails";
    private static final String STATE_SUBJECT = "oauth-state";

    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<>() {
            };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final String googleClientId;
    private final String googleClientSecret;
    private final String githubClientId;
    private final String githubClientSecret;
    private final String backendUrl;
    private final String frontendUrl;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RestClient restClient = RestClient.create();

    public SocialAuthService(@Value("${GOOGLE_CLIENT_ID:}") String googleClientId,
                             @Value("${GOOGLE_CLIENT_SECRET:}") String googleClientSecret,
                             @Value("${GITHUB_LOGIN_CLIENT_ID:}") String githubClientId,
                             @Value("${GITHUB_LOGIN_CLIENT_SECRET:}") String githubClientSecret,
                             @Value("${BACKEND_URL:https://code-review-master.onrender.com}") String backendUrl,
                             @Value("${FRONTEND_URL:http://localhost:5173}") String frontendUrl,
                             JwtService jwtService,
                             UserRepository userRepository,
                             PasswordEncoder passwordEncoder) {
        this.googleClientId = googleClientId;
        this.googleClientSecret = googleClientSecret;
        this.githubClientId = githubClientId;
        this.githubClientSecret = githubClientSecret;
        this.backendUrl = backendUrl;
        this.frontendUrl = frontendUrl;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String frontendUrl() {
        return frontendUrl;
    }

    public String googleAuthorizeUrl() {
        return UriComponentsBuilder.fromUriString(GOOGLE_AUTHORIZE)
                .queryParam("client_id", googleClientId)
                .queryParam("redirect_uri", googleCallbackUrl())
                .queryParam("response_type", "code")
                .queryParam("scope", "openid email profile")
                .queryParam("state", newState())
                .queryParam("prompt", "select_account")
                .build()
                .encode()
                .toUriString();
    }

    public String githubAuthorizeUrl() {
        return UriComponentsBuilder.fromUriString(GITHUB_AUTHORIZE)
                .queryParam("client_id", githubClientId)
                .queryParam("redirect_uri", githubCallbackUrl())
                .queryParam("scope", "read:user user:email")
                .queryParam("state", newState())
                .build()
                .encode()
                .toUriString();
    }

    public String loginWithGoogle(String code, String state) {
        verifyState(code, state);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", googleClientId);
        form.add("client_secret", googleClientSecret);
        form.add("redirect_uri", googleCallbackUrl());
        form.add("grant_type", "authorization_code");

        Map<String, Object> token = restClient.post()
                .uri(GOOGLE_TOKEN)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(MAP_TYPE);
        String accessToken = requireAccessToken(token);

        Map<String, Object> info = restClient.get()
                .uri(GOOGLE_USERINFO)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(MAP_TYPE);

        if (info == null || info.get("email") == null || !Boolean.TRUE.equals(info.get("email_verified"))) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Google did not return a verified email address");
        }
        return signIn(String.valueOf(info.get("email")), (String) info.get("name"));
    }

    /** Returns a Code Master login token for the GitHub user. */
    public String loginWithGithub(String code, String state) {
        verifyState(code, state);

        Map<String, Object> token = restClient.post()
                .uri(GITHUB_TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "client_id", githubClientId,
                        "client_secret", githubClientSecret,
                        "code", code,
                        "redirect_uri", githubCallbackUrl()))
                .retrieve()
                .body(MAP_TYPE);
        String accessToken = requireAccessToken(token);

        Map<String, Object> user = restClient.get()
                .uri(GITHUB_USER)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(MAP_TYPE);
        List<Map<String, Object>> emails = restClient.get()
                .uri(GITHUB_EMAILS)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(LIST_TYPE);

        String email = emails == null ? null : emails.stream()
                .filter(e -> Boolean.TRUE.equals(e.get("primary")) && Boolean.TRUE.equals(e.get("verified")))
                .map(e -> String.valueOf(e.get("email")))
                .findFirst()
                .orElse(null);
        if (email == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Your GitHub account has no verified primary email. Add one on GitHub and try again.");
        }
        String name = user == null ? null : (user.get("name") != null ? String.valueOf(user.get("name")) : String.valueOf(user.get("login")));
        return signIn(email, name);
    }

    private String signIn(String email, String name) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalized).orElse(null);

        if (user == null) {
            String displayName = (name == null || name.isBlank())
                    ? normalized.substring(0, normalized.indexOf('@'))
                    : name.trim();
            if (displayName.length() > 100) {
                displayName = displayName.substring(0, 100);
            }
            user = new User(displayName, normalized, passwordEncoder.encode(UUID.randomUUID().toString()));
            user = userRepository.save(user);
        } else if (!user.isEnabled()) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "This account is not active. Verify your email with the code we sent, or contact an administrator.");
        }
        return jwtService.generateToken(user.getEmail());
    }

    private String requireAccessToken(Map<String, Object> token) {
        if (token == null || token.get("access_token") == null) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "The sign-in provider did not return a token");
        }
        return token.get("access_token").toString();
    }

    private String newState() {
        return jwtService.generateToken(STATE_SUBJECT);
    }

    private void verifyState(String code, String state) {
        if (code == null || state == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Sign-in was not completed. Try again.");
        }
        try {
            if (STATE_SUBJECT.equals(jwtService.extractEmail(state))) {
                return;
            }
        } catch (RuntimeException ignored) {
            // fall through to the error below
        }
        throw new BusinessException(HttpStatus.BAD_REQUEST, "The sign-in link has expired. Try again.");
    }

    private String googleCallbackUrl() {
        return backendUrl + "/api/auth/oauth/google/callback";
    }

    private String githubCallbackUrl() {
        return backendUrl + "/api/auth/oauth/github/callback";
    }
}