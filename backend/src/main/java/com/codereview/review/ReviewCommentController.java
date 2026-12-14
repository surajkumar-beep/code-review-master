package com.codereview.review;

import com.codereview.common.dto.ApiResponse;
import com.codereview.history.HistoryEventType;
import com.codereview.history.HistoryService;
import com.codereview.notification.NotificationService;
import com.codereview.realtime.RealtimeService;
import com.codereview.review.dto.CommentResponse;
import com.codereview.review.dto.CreateCommentRequest;
import com.codereview.review.dto.CreateSuggestionRequest;
import com.codereview.review.dto.ReplyRequest;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewCommentController {

    private final ReviewCommentService commentService;
    private final UserService userService;
    private final RealtimeService realtimeService;
    private final NotificationService notificationService;
    private final HistoryService historyService;

    @PostMapping("/api/review-requests/{id}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> create(@PathVariable Long id,
                                                               @Valid @RequestBody CreateCommentRequest request,
                                                               Authentication authentication) {
        User actor = actor(authentication);
        CommentResponse data = commentService.create(id, request, actor);
        realtimeService.publish(data.reviewRequestId(), "COMMENT_ADDED", data);
        historyService.record(commentService.requestOf(id), actor, HistoryEventType.COMMENT_ADDED,
                actor.getFullName() + " commented on " + data.filePath() + ":" + data.line());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Comment added", data));
    }

    @GetMapping("/api/review-requests/{id}/comments")
    public ApiResponse<List<CommentResponse>> list(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(commentService.list(id, actor(authentication)));
    }

    @DeleteMapping("/api/comments/{commentId}")
    public ApiResponse<Void> delete(@PathVariable Long commentId, Authentication authentication) {
        commentService.delete(commentId, actor(authentication));
        return ApiResponse.ok("Comment deleted", null);
    }

    @PostMapping("/api/comments/{commentId}/replies")
    public ResponseEntity<ApiResponse<CommentResponse>> reply(@PathVariable Long commentId,
                                                              @Valid @RequestBody ReplyRequest request,
                                                              Authentication authentication) {
        User actor = actor(authentication);
        CommentResponse data = commentService.reply(commentId, request.body(), actor);
        realtimeService.publish(data.reviewRequestId(), "REPLY_ADDED", data);
        notificationService.notifyReply(commentId, actor, request.body().trim());
        historyService.record(commentService.requestOf(data.reviewRequestId()), actor, HistoryEventType.REPLY_ADDED,
                actor.getFullName() + " replied on " + data.filePath() + ":" + data.line());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Reply added", data));
    }

    @PostMapping("/api/comments/{commentId}/resolve")
    public ApiResponse<CommentResponse> resolve(@PathVariable Long commentId, Authentication authentication) {
        User actor = actor(authentication);
        CommentResponse data = commentService.setResolved(commentId, true, actor);
        realtimeService.publish(data.reviewRequestId(), "THREAD_RESOLVED", data);
        notificationService.notifyThreadResolved(commentId, actor);
        historyService.record(commentService.requestOf(data.reviewRequestId()), actor, HistoryEventType.THREAD_RESOLVED,
                actor.getFullName() + " resolved a thread on " + data.filePath() + ":" + data.line());
        return ApiResponse.ok("Thread resolved", data);
    }

    @PostMapping("/api/comments/{commentId}/unresolve")
    public ApiResponse<CommentResponse> unresolve(@PathVariable Long commentId, Authentication authentication) {
        User actor = actor(authentication);
        CommentResponse data = commentService.setResolved(commentId, false, actor);
        realtimeService.publish(data.reviewRequestId(), "THREAD_REOPENED", data);
        historyService.record(commentService.requestOf(data.reviewRequestId()), actor, HistoryEventType.THREAD_REOPENED,
                actor.getFullName() + " reopened a thread on " + data.filePath() + ":" + data.line());
        return ApiResponse.ok("Thread reopened", data);
    }

    @PostMapping("/api/review-requests/{id}/suggestions")
    public ResponseEntity<ApiResponse<CommentResponse>> suggest(@PathVariable Long id,
                                                                @Valid @RequestBody CreateSuggestionRequest request,
                                                                Authentication authentication) {
        CommentResponse data = commentService.createSuggestion(id, request, actor(authentication));
        realtimeService.publish(data.reviewRequestId(), "SUGGESTION_ADDED", data);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Suggestion added", data));
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}