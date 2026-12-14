package com.codereview.analysis;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnalysisFindingRepository extends JpaRepository<AnalysisFinding, Long> {

    List<AnalysisFinding> findByReviewRequestIdOrderByIdAsc(Long reviewRequestId);

    void deleteByReviewRequestIdAndSource(Long reviewRequestId, AnalysisSource source);
}