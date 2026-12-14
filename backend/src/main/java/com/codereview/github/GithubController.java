package com.codereview.github;

import com.codereview.common.dto.ApiResponse;
import com.codereview.github.dto.ConnectGithubRequest;
import com.codereview.github.dto.GithubStatusResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/github")
@RequiredArgsConstructor
public class GithubController {

    private final GithubAccountService githubAccountService;
    private final CodeRepoService codeRepoService;
    private final UserService userService;

    @PostMapping("/connect")
    public ApiResponse<GithubStatusResponse> connect(@Valid @RequestBody ConnectGithubRequest request,
                                                     Authentication authentication) {
        GithubAccount account = githubAccountService.connect(actor(authentication), request.token());
        return ApiResponse.ok("GitHub account connected", GithubStatusResponse.from(account));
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

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}