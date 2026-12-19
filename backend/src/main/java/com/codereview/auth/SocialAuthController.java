package com.codereview.auth;

import com.codereview.common.dto.ApiResponse;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/auth/oauth")
@RequiredArgsConstructor
public class SocialAuthController {

    private final SocialAuthService socialAuthService;

    @GetMapping("/google/start")
    public ResponseEntity<Void> googleStart() {
        return redirect(socialAuthService.googleAuthorizeUrl());
    }

    @GetMapping("/google/callback")
    public ResponseEntity<Void> googleCallback(@RequestParam(required = false) String code,
                                               @RequestParam(required = false) String state,
                                               @RequestParam(required = false) String error) {
        return finish(error, () -> socialAuthService.loginWithGoogle(code, state));
    }

    @GetMapping("/github/start")
    public ResponseEntity<Void> githubStart() {
        return redirect(socialAuthService.githubAuthorizeUrl());
    }

    @GetMapping("/github/callback")
    public ResponseEntity<Void> githubCallback(@RequestParam(required = false) String code,
                                               @RequestParam(required = false) String state,
                                               @RequestParam(required = false) String error) {
        return finish(error, () -> socialAuthService.loginWithGithub(code, state));
    }

    @GetMapping("/google/url")
    public ApiResponse<Map<String, String>> googleUrl() {
        return ApiResponse.ok(Map.of("url", socialAuthService.googleAuthorizeUrl()));
    }

    @GetMapping("/github/url")
    public ApiResponse<Map<String, String>> githubUrl() {
        return ApiResponse.ok(Map.of("url", socialAuthService.githubAuthorizeUrl()));
    }

    private ResponseEntity<Void> finish(String error, Supplier<String> login) {
        String target = socialAuthService.frontendUrl() + "/oauth-callback";
        if (error != null) {
            return redirect(target + "?error=" + encode("Sign-in was cancelled."));
        }
        try {
            String token = login.get();
            return redirect(target + "#token=" + encode(token));
        } catch (RuntimeException ex) {
            String message = ex instanceof com.codereview.common.exception.BusinessException
                    ? ex.getMessage()
                    : "Sign-in failed. Try again.";
            return redirect(target + "?error=" + encode(message));
        }
    }

    private ResponseEntity<Void> redirect(String url) {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).build();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}