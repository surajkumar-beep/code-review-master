package com.codereview.github;

import com.codereview.common.dto.ApiResponse;
import com.codereview.github.dto.ImportRepositoryRequest;
import com.codereview.github.dto.RepositoryResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CodeRepoController {

    private final CodeRepoService codeRepoService;
    private final UserService userService;

    @PostMapping("/api/projects/{projectId}/repositories")
    public ResponseEntity<ApiResponse<RepositoryResponse>> importRepository(
            @PathVariable Long projectId,
            @Valid @RequestBody ImportRepositoryRequest request,
            Authentication authentication) {
        CodeRepo repo = codeRepoService.importRepository(projectId, request.fullName(), actor(authentication));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Repository imported", RepositoryResponse.from(repo)));
    }

    @GetMapping("/api/projects/{projectId}/repositories")
    public ApiResponse<List<RepositoryResponse>> listRepositories(@PathVariable Long projectId,
                                                                  Authentication authentication) {
        List<RepositoryResponse> data = codeRepoService.listForProject(projectId, actor(authentication))
                .stream()
                .map(RepositoryResponse::from)
                .toList();
        return ApiResponse.ok(data);
    }

    @DeleteMapping("/api/projects/{projectId}/repositories/{repoId}")
    public ApiResponse<Void> removeRepository(@PathVariable Long projectId,
                                              @PathVariable Long repoId,
                                              Authentication authentication) {
        codeRepoService.remove(projectId, repoId, actor(authentication));
        return ApiResponse.ok("Repository removed from project", null);
    }

    @GetMapping("/api/repositories/{repoId}")
    public ApiResponse<RepositoryResponse> getRepository(@PathVariable Long repoId,
                                                         Authentication authentication) {
        return ApiResponse.ok(RepositoryResponse.from(codeRepoService.get(repoId, actor(authentication))));
    }

    @GetMapping("/api/repositories/{repoId}/branches")
    public ApiResponse<List<GithubClient.GithubBranch>> branches(@PathVariable Long repoId,
                                                                 Authentication authentication) {
        return ApiResponse.ok(codeRepoService.branches(repoId, actor(authentication)));
    }

    @GetMapping("/api/repositories/{repoId}/commits")
    public ApiResponse<List<GithubClient.GithubCommit>> commits(@PathVariable Long repoId,
                                                                @RequestParam(required = false) String branch,
                                                                Authentication authentication) {
        return ApiResponse.ok(codeRepoService.commits(repoId, branch, actor(authentication)));
    }

    @GetMapping("/api/repositories/{repoId}/pulls")
    public ApiResponse<List<GithubClient.GithubPullRequest>> pullRequests(
            @PathVariable Long repoId,
            @RequestParam(defaultValue = "open") String state,
            Authentication authentication) {
        return ApiResponse.ok(codeRepoService.pullRequests(repoId, state, actor(authentication)));
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}