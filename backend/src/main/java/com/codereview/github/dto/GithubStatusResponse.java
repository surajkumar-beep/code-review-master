package com.codereview.github.dto;

import com.codereview.github.GithubAccount;

import java.time.Instant;

public record GithubStatusResponse(boolean connected, String githubLogin, Instant connectedAt) {

    public static GithubStatusResponse from(GithubAccount account) {
        return new GithubStatusResponse(true, account.getGithubLogin(), account.getConnectedAt());
    }

    public static GithubStatusResponse disconnected() {
        return new GithubStatusResponse(false, null, null);
    }
}