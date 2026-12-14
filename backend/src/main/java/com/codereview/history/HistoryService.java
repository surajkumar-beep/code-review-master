package com.codereview.history;

import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.history.dto.HistoryEntryResponse;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final ReviewHistoryRepository historyRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;

    @Transactional
    public void record(ReviewRequest request, User actor, HistoryEventType type, String summary) {
        historyRepository.save(new ReviewHistory(request, actor, type, summary));
    }

    @Transactional(readOnly = true)
    public List<HistoryEntryResponse> timeline(Long reviewRequestId, User actor) {
        ReviewRequest request = reviewRequestRepository.findById(reviewRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", reviewRequestId));
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        return historyRepository.findByReviewRequestIdOrderByIdAsc(reviewRequestId).stream()
                .map(HistoryEntryResponse::from)
                .toList();
    }
}