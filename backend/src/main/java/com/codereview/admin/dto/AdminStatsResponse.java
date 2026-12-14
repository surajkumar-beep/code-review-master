package com.codereview.admin.dto;

public record AdminStatsResponse(long totalUsers, long disabledUsers, long totalProjects, long totalReviews, long openReviews) {
}