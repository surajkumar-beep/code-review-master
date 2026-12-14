package com.codereview.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendChatRequest(
        @NotBlank @Size(max = 1000) String body
) {
}