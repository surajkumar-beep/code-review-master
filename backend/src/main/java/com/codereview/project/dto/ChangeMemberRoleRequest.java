package com.codereview.project.dto;

import com.codereview.project.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record ChangeMemberRoleRequest(@NotNull ProjectRole projectRole) {
}