package com.codereview.review.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateReviewRequest(@NotNull @Positive Integer pullNumber) {
}