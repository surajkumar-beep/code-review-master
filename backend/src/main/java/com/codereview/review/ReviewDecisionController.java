package com.codereview.review;

import com.codereview.common.dto.ApiResponse;
import com.codereview.history.HistoryEventType;
import com.codereview.history.HistoryService;
import com.codereview.notification.NotificationService;
import com.codereview.realtime.RealtimeService;
import com.codereview.review.dto.DecisionResponse;
import com.codereview.review.dto.SubmitDecisionRequest;
import com.codereview.user.User;
import com.codereview.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewDecisionController {

    private final ReviewDecisionService decisionService;
    private final UserService userService;
    private final RealtimeService realtimeService;
    private final NotificationService notificationService;
    private final HistoryService historyService;
    private final ReviewRequestService reviewRequestService;

    @PostMapping("/api/review-requests/{id}/decisions")
    public ApiResponse<DecisionResponse> submit(@PathVariable Long id,
                                                @Valid @RequestBody SubmitDecisionRequest request,
                                                Authentication authentication) {
        User actor = actor(authentication);
        DecisionResponse data = decisionService.submit(id, request, actor);
        realtimeService.publish(data.reviewRequestId(), "DECISION_SUBMITTED", data);
        notificationService.notifyDecision(id, data.reviewerId(), data.reviewerName(), data.decision());
        historyService.record(reviewRequestService.requestOf(id), actor, HistoryEventType.DECISION_SUBMITTED,
                actor.getFullName() + " marked this review as " + data.decision());
        return ApiResponse.ok("Decision recorded", data);
    }

    @GetMapping("/api/review-requests/{id}/decisions")
    public ApiResponse<List<DecisionResponse>> list(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(decisionService.list(id, actor(authentication)));
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}