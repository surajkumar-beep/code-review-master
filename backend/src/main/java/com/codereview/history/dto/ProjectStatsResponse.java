package com.codereview.history.dto;

import java.util.List;
import java.util.Map;

public record ProjectStatsResponse(
        Long projectId,
        String projectName,
        long totalReviews,
        Map<String, Long> byStatus,
        Double averageCompletionHours,
        List<ReviewerActivity> reviewerActivity
) {

    public record ReviewerActivity(Long userId, String fullName, long decisions, long comments) {
    }
}