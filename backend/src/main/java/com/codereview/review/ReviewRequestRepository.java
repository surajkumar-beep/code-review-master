package com.codereview.review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRequestRepository extends JpaRepository<ReviewRequest, Long> {

    boolean existsByRepositoryIdAndPullNumber(Long repositoryId, int pullNumber);

    List<ReviewRequest> findByRepositoryProjectId(Long projectId);

    List<ReviewRequest> findByRepositoryProjectIdAndStatus(Long projectId, ReviewStatus status);

    List<ReviewRequest> findByCreatedById(Long userId);

    long countByStatus(ReviewStatus status);

    @Query("select p.id from ReviewRequest r join r.repository c join c.project p where r.id = :id")
    Optional<Long> findProjectIdByRequestId(@Param("id") Long id);
}