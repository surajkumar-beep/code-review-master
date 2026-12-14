package com.codereview.review.dto;

import com.codereview.review.ReviewAssignment;
import com.codereview.user.User;

import java.time.Instant;

public record ReviewerResponse(Long userId, String fullName, String email, Instant deadline) {

    public static ReviewerResponse from(ReviewAssignment assignment) {
        User reviewer = assignment.getReviewer();
        return new ReviewerResponse(
                reviewer.getId(),
                reviewer.getFullName(),
                reviewer.getEmail(),
                assignment.getDeadline()
        );
    }
}