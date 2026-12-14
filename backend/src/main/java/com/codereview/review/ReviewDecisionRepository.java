package com.codereview.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewDecisionRepository extends JpaRepository<ReviewDecision, Long> {

    List<ReviewDecision> findByReviewRequestIdOrderByIdAsc(Long reviewRequestId);

    Optional<ReviewDecision> findByReviewRequestIdAndReviewerId(Long reviewRequestId, Long reviewerId);
}