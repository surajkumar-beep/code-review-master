package com.codereview.github;

import com.codereview.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Component
public class GithubClient {

    private final RestClient restClient;

    public GithubClient(@Value("${github.api-base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader(HttpHeaders.USER_AGENT, "code-review-platform")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .build();
    }

    public GithubUser fetchUser(String token) {
        return call(token, "/user", new ParameterizedTypeReference<GithubUser>() {});
    }

    public List<GithubRepo> listRepositories(String token) {
        return call(token, "/user/repos?per_page=100&sort=updated",
                new ParameterizedTypeReference<List<GithubRepo>>() {});
    }

    public GithubRepo fetchRepository(String token, String fullName) {
        return call(token, "/repos/" + fullName, new ParameterizedTypeReference<GithubRepo>() {});
    }

    public List<GithubBranch> listBranches(String token, String fullName) {
        return call(token, "/repos/" + fullName + "/branches?per_page=100",
                new ParameterizedTypeReference<List<GithubBranch>>() {});
    }

    public List<GithubCommit> listCommits(String token, String fullName, String branch) {
        String path = "/repos/" + fullName + "/commits?per_page=30";
        if (branch != null && !branch.isBlank()) {
            path += "&sha=" + branch.trim();
        }
        return call(token, path, new ParameterizedTypeReference<List<GithubCommit>>() {});
    }

    public List<GithubPullRequest> listPullRequests(String token, String fullName, String state) {
        return call(token, "/repos/" + fullName + "/pulls?state=" + state + "&per_page=30",
                new ParameterizedTypeReference<List<GithubPullRequest>>() {});
    }

    public GithubPullRequest fetchPullRequest(String token, String fullName, int number) {
        return call(token, "/repos/" + fullName + "/pulls/" + number,
                new ParameterizedTypeReference<GithubPullRequest>() {});
    }

    public List<GithubPullFile> listPullFiles(String token, String fullName, int number) {
        return call(token, "/repos/" + fullName + "/pulls/" + number + "/files?per_page=100",
                new ParameterizedTypeReference<List<GithubPullFile>>() {});
    }

    private <T> T call(String token, String path, ParameterizedTypeReference<T> type) {
        try {
            return restClient.get()
                    .uri(path)
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve()
                    .body(type);
        } catch (RestClientResponseException ex) {
            throw translate(ex);
        } catch (RestClientException ex) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY, "Could not reach GitHub");
        }
    }

    private BusinessException translate(RestClientResponseException ex) {
        int status = ex.getStatusCode().value();
        if (status == 401) {
            return new BusinessException(HttpStatus.BAD_REQUEST, "GitHub token is invalid or expired");
        }
        if (status == 404) {
            return new BusinessException(HttpStatus.NOT_FOUND,
                    "Repository not found or not accessible with this token");
        }
        return new BusinessException(HttpStatus.BAD_GATEWAY, "GitHub returned status " + status);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubUser(long id, String login) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubRepo(
            long id,
            String name,
            @JsonProperty("full_name") String fullName,
            @JsonProperty("default_branch") String defaultBranch,
            @JsonProperty("html_url") String htmlUrl,
            @JsonProperty("private") boolean privateRepo
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubBranch(String name) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubCommit(
            String sha,
            @JsonProperty("html_url") String htmlUrl,
            CommitInfo commit
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CommitInfo(String message, CommitAuthor author) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CommitAuthor(String name, String date) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubPullRequest(
            long number,
            String title,
            String state,
            @JsonProperty("html_url") String htmlUrl,
            GithubPullUser user,
            GithubRef head,
            GithubRef base,
            @JsonProperty("merged_at") String mergedAt
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubRef(String ref) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubPullUser(String login) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GithubPullFile(
            String filename,
            String status,
            int additions,
            int deletions,
            String patch
    ) {
    }
}