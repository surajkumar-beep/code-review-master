package com.codereview.auth.dto;

import com.codereview.user.dto.UserResponse;

public record AuthResponse(String token, UserResponse user) {
}