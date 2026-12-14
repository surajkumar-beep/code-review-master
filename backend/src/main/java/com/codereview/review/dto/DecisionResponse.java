package com.codereview.review.dto;

import com.codereview.review.ReviewDecision;
import com.codereview.review.ReviewDecisionType;
import com.codereview.review.ReviewStatus;

import java.time.Instant;

public record DecisionResponse(
        Long reviewRequestId,
        Long reviewerId,
        String reviewerName,
        ReviewDecisionType decision,
        String note,
        ReviewStatus requestStatus,
        Instant updatedAt
) {

    public static DecisionResponse from(ReviewDecision decision, ReviewStatus requestStatus) {
        return new DecisionResponse(
                decision.getReviewRequest().getId(),
                decision.getReviewer().getId(),
                decision.getReviewer().getFullName(),
                decision.getDecision(),
                decision.getNote(),
                requestStatus,
                decision.getUpdatedAt()
        );
    }
}