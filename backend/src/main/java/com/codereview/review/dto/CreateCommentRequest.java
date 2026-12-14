package com.codereview.review.dto;

import com.codereview.review.ReviewCommentSide;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotBlank @Size(max = 500) String filePath,
        @NotNull ReviewCommentSide side,
        @NotNull @Positive Integer line,
        @NotBlank @Size(max = 2000) String body
) {
}