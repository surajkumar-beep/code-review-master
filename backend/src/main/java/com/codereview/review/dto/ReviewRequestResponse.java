package com.codereview.review.dto;

import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewStatus;

import java.time.Instant;
import java.util.List;

public record ReviewRequestResponse(
        Long id,
        Long repositoryId,
        Long projectId,
        int pullNumber,
        String title,
        String authorLogin,
        String sourceBranch,
        String targetBranch,
        String htmlUrl,
        ReviewStatus status,
        Long createdById,
        Instant createdAt,
        List<ReviewerResponse> reviewers
) {

    public static ReviewRequestResponse from(ReviewRequest request, List<ReviewerResponse> reviewers) {
        return new ReviewRequestResponse(
                request.getId(),
                request.getRepository().getId(),
                request.getRepository().getProject().getId(),
                request.getPullNumber(),
                request.getTitle(),
                request.getAuthorLogin(),
                request.getSourceBranch(),
                request.getTargetBranch(),
                request.getHtmlUrl(),
                request.getStatus(),
                request.getCreatedBy().getId(),
                request.getCreatedAt(),
                reviewers
        );
    }
}