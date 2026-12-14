package com.codereview.history;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewHistoryRepository extends JpaRepository<ReviewHistory, Long> {

    List<ReviewHistory> findByReviewRequestIdOrderByIdAsc(Long reviewRequestId);
}