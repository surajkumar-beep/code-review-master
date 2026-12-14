package com.codereview.user.dto;

import com.codereview.user.GlobalRole;
import com.codereview.user.User;

public record UserResponse(Long id, String fullName, String email, GlobalRole globalRole) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getGlobalRole());
    }
}