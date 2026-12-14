package com.codereview.github.dto;

import jakarta.validation.constraints.NotBlank;

public record ImportRepositoryRequest(@NotBlank String fullName) {
}