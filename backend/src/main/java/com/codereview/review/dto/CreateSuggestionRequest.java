package com.codereview.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateSuggestionRequest(
        @NotBlank @Size(max = 500) String filePath,
        @NotNull @Positive Integer line,
        @NotBlank @Size(max = 2000) String body,
        @NotBlank @Size(max = 4000) String suggestedCode
) {
}