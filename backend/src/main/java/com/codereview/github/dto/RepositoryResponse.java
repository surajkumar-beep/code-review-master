package com.codereview.github.dto;

import com.codereview.github.CodeRepo;

public record RepositoryResponse(
        Long id,
        Long projectId,
        Long githubRepoId,
        String fullName,
        String name,
        String defaultBranch,
        String htmlUrl,
        boolean privateRepo
) {

    public static RepositoryResponse from(CodeRepo repo) {
        return new RepositoryResponse(
                repo.getId(),
                repo.getProject().getId(),
                repo.getGithubRepoId(),
                repo.getFullName(),
                repo.getName(),
                repo.getDefaultBranch(),
                repo.getHtmlUrl(),
                repo.isPrivateRepo()
        );
    }
}