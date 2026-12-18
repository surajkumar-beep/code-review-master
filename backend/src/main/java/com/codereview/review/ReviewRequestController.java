package com.codereview.review;

import com.codereview.common.dto.ApiResponse;
import com.codereview.history.HistoryEventType;
import com.codereview.history.HistoryService;
import com.codereview.notification.NotificationService;
import com.codereview.review.dto.AssignReviewerRequest;
import com.codereview.review.dto.CreateReviewRequest;
import com.codereview.review.dto.ReviewRequestResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewRequestController {

    private final ReviewRequestService reviewRequestService;
    private final UserService userService;
    private final NotificationService notificationService;
    private final HistoryService historyService;

    @PostMapping("/api/repositories/{repoId}/review-requests")
    public ResponseEntity<ApiResponse<ReviewRequestResponse>> create(@PathVariable Long repoId,
                                                                     @Valid @RequestBody CreateReviewRequest request,
                                                                     Authentication authentication) {
        User actor = actor(authentication);
        ReviewRequestResponse data = reviewRequestService.create(repoId, request.pullNumber(), actor);
        historyService.record(reviewRequestService.requestOf(data.id()), actor, HistoryEventType.REVIEW_CREATED,
                actor.getFullName() + " created the review for PR #" + data.pullNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Review request created", data));
    }

    @GetMapping("/api/projects/{projectId}/review-requests")
    public ApiResponse<List<ReviewRequestResponse>> listForProject(@PathVariable Long projectId,
                                                                   @RequestParam(required = false) ReviewStatus status,
                                                                   Authentication authentication) {
        return ApiResponse.ok(reviewRequestService.listForProject(projectId, status, actor(authentication)));
    }

    @GetMapping("/api/review-requests/{id}")
    public ApiResponse<ReviewRequestResponse> get(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(reviewRequestService.get(id, actor(authentication)));
    }

    @PostMapping("/api/review-requests/{id}/refresh")
    public ApiResponse<ReviewRequestResponse> refresh(@PathVariable Long id, Authentication authentication) {
        User actor = actor(authentication);
        ReviewStatus before = reviewRequestService.requestOf(id).getStatus();
        ReviewRequestResponse data = reviewRequestService.refresh(id, actor);
        if (before != data.status()) {
            historyService.record(reviewRequestService.requestOf(id), actor, HistoryEventType.STATUS_CHANGED,
                    "Status changed from " + before + " to " + data.status() + " after a GitHub refresh");
        }
        return ApiResponse.ok("Review request refreshed from GitHub", data);
    }

    @PostMapping("/api/review-requests/{id}/reviewers")
    public ApiResponse<ReviewRequestResponse> assignReviewer(@PathVariable Long id,
                                                             @Valid @RequestBody AssignReviewerRequest request,
                                                             Authentication authentication) {
        User actor = actor(authentication);
        ReviewRequestResponse data = reviewRequestService.assignReviewer(id, request, actor);
        User reviewer = userService.getById(request.userId());
        notificationService.notifyReviewAssigned(id, request.userId());
        historyService.record(reviewRequestService.requestOf(id), actor, HistoryEventType.REVIEWER_ASSIGNED,
                actor.getFullName() + " assigned a reviewer (" + reviewer.getFullName() + ")");
        return ApiResponse.ok("Reviewer assigned", data);
    }

    @DeleteMapping("/api/review-requests/{id}/reviewers/{userId}")
    public ApiResponse<ReviewRequestResponse> removeReviewer(@PathVariable Long id,
                                                             @PathVariable Long userId,
                                                             Authentication authentication) {
        User actor = actor(authentication);
        User reviewer = userService.getById(userId);
        ReviewRequestResponse data = reviewRequestService.removeReviewer(id, userId, actor);
        historyService.record(reviewRequestService.requestOf(id), actor, HistoryEventType.REVIEWER_REMOVED,
                actor.getFullName() + " removed a reviewer (" + reviewer.getFullName() + ")");
        return ApiResponse.ok("Reviewer removed", data);
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}