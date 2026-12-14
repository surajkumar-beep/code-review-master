package com.codereview.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewCommentRepository extends JpaRepository<ReviewComment, Long> {

    List<ReviewComment> findByReviewRequestIdOrderByIdAsc(Long reviewRequestId);

    List<ReviewComment> findByParentId(Long parentId);
}