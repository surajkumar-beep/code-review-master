package com.codereview.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateProfileRequest(
        @Size(max = 100) String fullName,
        @Size(max = 500) String bio,
        @Min(0) @Max(60) Integer experienceYears,
        @Size(max = 30) Set<@NotBlank @Size(max = 50) String> skills
) {
}