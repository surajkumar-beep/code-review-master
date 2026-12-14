package com.codereview.user.dto;

import com.codereview.user.GlobalRole;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(@NotNull GlobalRole globalRole) {
}