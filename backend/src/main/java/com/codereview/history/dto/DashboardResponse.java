package com.codereview.history.dto;

import java.util.List;

public record DashboardResponse(
        long pendingReviews,
        long completedReviews,
        long openReviewsCreatedByMe,
        List<ReviewSummary> myPendingReviews
) {

    public record ReviewSummary(Long id, String title, String status, String projectName, String repositoryName) {
    }
}