package com.codereview.dashboard;

public record MetricsResponse(Double avgReviewHours, Integer codeQualityScore, int reviewsTimed, int reviewsAnalysed) {
}