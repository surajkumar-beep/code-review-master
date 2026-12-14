package com.codereview.github.dto;

import jakarta.validation.constraints.NotBlank;

public record ConnectGithubRequest(@NotBlank String token) {
}