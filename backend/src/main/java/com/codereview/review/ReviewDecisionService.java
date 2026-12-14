package com.codereview.review;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.project.ProjectService;
import com.codereview.review.dto.DecisionResponse;
import com.codereview.review.dto.SubmitDecisionRequest;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewDecisionService {

    private final ReviewRequestRepository reviewRequestRepository;
    private final ReviewAssignmentRepository assignmentRepository;
    private final ReviewDecisionRepository decisionRepository;
    private final ProjectService projectService;

    @Transactional
    public DecisionResponse submit(Long reviewRequestId, SubmitDecisionRequest body, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);

        if (isClosed(request)) {
            throw new BusinessException(HttpStatus.CONFLICT, "This review is already merged or closed");
        }
        if (request.getCreatedBy().getId().equals(actor.getId())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "You cannot review your own pull request");
        }
        if (!assignmentRepository.existsByReviewRequestIdAndReviewerId(reviewRequestId, actor.getId())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Only assigned reviewers can submit a decision");
        }

        ReviewDecision decision = decisionRepository
                .findByReviewRequestIdAndReviewerId(reviewRequestId, actor.getId())
                .orElseGet(() -> new ReviewDecision(request, actor));
        decision.setDecision(body.decision());
        decision.setNote(trimToNull(body.note()));
        ReviewDecision saved = decisionRepository.save(decision);

        request.setStatus(deriveStatus(request));
        return DecisionResponse.from(saved, request.getStatus());
    }

    @Transactional(readOnly = true)
    public List<DecisionResponse> list(Long reviewRequestId, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        return decisionRepository.findByReviewRequestIdOrderByIdAsc(reviewRequestId).stream()
                .map(decision -> DecisionResponse.from(decision, request.getStatus()))
                .toList();
    }

    @Transactional
    public void dropDecision(ReviewRequest request, Long reviewerId) {
        decisionRepository.findByReviewRequestIdAndReviewerId(request.getId(), reviewerId)
                .ifPresent(decisionRepository::delete);
        if (!isClosed(request)) {
            request.setStatus(deriveStatus(request));
        }
    }

    private ReviewStatus deriveStatus(ReviewRequest request) {
        List<ReviewDecisionType> types = decisionRepository
                .findByReviewRequestIdOrderByIdAsc(request.getId()).stream()
                .map(ReviewDecision::getDecision)
                .toList();
        if (types.contains(ReviewDecisionType.REJECTED)) {
            return ReviewStatus.REJECTED;
        }
        if (types.contains(ReviewDecisionType.CHANGES_REQUESTED)) {
            return ReviewStatus.CHANGES_REQUESTED;
        }
        if (types.contains(ReviewDecisionType.APPROVED)) {
            return ReviewStatus.APPROVED;
        }
        return ReviewStatus.OPEN;
    }

    private boolean isClosed(ReviewRequest request) {
        return request.getStatus() == ReviewStatus.MERGED || request.getStatus() == ReviewStatus.CLOSED;
    }

    private ReviewRequest findRequest(Long id) {
        return reviewRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", id));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}