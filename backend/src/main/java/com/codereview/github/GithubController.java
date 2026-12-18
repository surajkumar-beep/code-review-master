package com.codereview.github;

import com.codereview.common.dto.ApiResponse;
import com.codereview.github.dto.GithubStatusResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class GithubController {

    private final GithubAccountService githubAccountService;
    private final GithubOAuthService githubOAuthService;
    private final CodeRepoService codeRepoService;
    private final UserService userService;

    @GetMapping("/oauth/start")
    public ApiResponse<Map<String, String>> oauthStart(Authentication authentication) {
        String url = githubOAuthService.authorizeUrl(authentication.getName());
        return ApiResponse.ok(Map.of("url", url));
    }

    @GetMapping("/oauth/callback")
    public ResponseEntity<Void> oauthCallback(@RequestParam(required = false) String code,
                                              @RequestParam(required = false) String state,
                                              @RequestParam(required = false) String error) {
        String target = githubOAuthService.frontendUrl() + "/github";
        if (error != null || code == null || state == null) {
            String message = error != null ? error : "GitHub connection was cancelled";
            return redirect(target + "?error=" + encode(message));
        }
        try {
            User user = userService.getByEmail(githubOAuthService.emailFromState(state));
            String token = githubOAuthService.exchangeCode(code);
            githubAccountService.connect(user, token);
            return redirect(target + "?connected=1");
        } catch (RuntimeException ex) {
            String message = ex.getMessage() == null ? "GitHub connection failed" : ex.getMessage();
            return redirect(target + "?error=" + encode(message));
        }
    }

    @GetMapping("/status")
    public ApiResponse<GithubStatusResponse> status(Authentication authentication) {
        return ApiResponse.ok(githubAccountService.find(actor(authentication))
                .map(GithubStatusResponse::from)
                .orElseGet(GithubStatusResponse::disconnected));
    }

    @DeleteMapping("/connect")
    public ApiResponse<Void> disconnect(Authentication authentication) {
        githubAccountService.disconnect(actor(authentication));
        return ApiResponse.ok("GitHub account disconnected", null);
    }

    @GetMapping("/repositories")
    public ApiResponse<List<GithubClient.GithubRepo>> availableRepositories(Authentication authentication) {
        return ApiResponse.ok(codeRepoService.availableRepositories(actor(authentication)));
    }

    private ResponseEntity<Void> redirect(String url) {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).build();
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}