package com.codereview.review.dto;

import com.codereview.review.ReviewDecisionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitDecisionRequest(
        @NotNull ReviewDecisionType decision,
        @Size(max = 2000) String note
) {
}