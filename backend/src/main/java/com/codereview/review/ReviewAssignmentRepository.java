package com.codereview.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewAssignmentRepository extends JpaRepository<ReviewAssignment, Long> {

    List<ReviewAssignment> findByReviewRequestId(Long reviewRequestId);
    List<ReviewAssignment> findByReviewerId(Long reviewerId);

    boolean existsByReviewRequestIdAndReviewerId(Long reviewRequestId, Long reviewerId);

    Optional<ReviewAssignment> findByReviewRequestIdAndReviewerId(Long reviewRequestId, Long reviewerId);
}