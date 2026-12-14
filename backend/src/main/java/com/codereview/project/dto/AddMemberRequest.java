package com.codereview.project.dto;

import com.codereview.project.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(
        @NotNull Long userId,
        @NotNull ProjectRole projectRole
) {
}