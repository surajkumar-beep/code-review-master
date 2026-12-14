package com.codereview.review.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record AssignReviewerRequest(@NotNull Long userId, Instant deadline) {
}