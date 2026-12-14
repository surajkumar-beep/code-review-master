package com.codereview.attachment;

import com.codereview.attachment.dto.AttachmentResponse;
import com.codereview.common.dto.ApiResponse;
import com.codereview.history.HistoryEventType;
import com.codereview.history.HistoryService;
import com.codereview.realtime.RealtimeService;
import com.codereview.review.ReviewRequestService;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;
    private final UserService userService;
    private final RealtimeService realtimeService;
    private final HistoryService historyService;
    private final ReviewRequestService reviewRequestService;

    @PostMapping("/api/review-requests/{id}/attachments")
    public ResponseEntity<ApiResponse<AttachmentResponse>> upload(@PathVariable Long id,
                                                                  @RequestParam("file") MultipartFile file,
                                                                  @RequestParam(value = "commentId", required = false) Long commentId,
                                                                  Authentication authentication) {
        User actor = actor(authentication);
        AttachmentResponse data = attachmentService.upload(id, commentId, file, actor);
        realtimeService.publish(id, "ATTACHMENT_ADDED", data);
        historyService.record(reviewRequestService.requestOf(id), actor, HistoryEventType.ATTACHMENT_ADDED,
                actor.getFullName() + " attached " + data.originalName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Attachment uploaded", data));
    }

    @GetMapping("/api/review-requests/{id}/attachments")
    public ApiResponse<List<AttachmentResponse>> list(@PathVariable Long id, Authentication authentication) {
        return ApiResponse.ok(attachmentService.list(id, actor(authentication)));
    }

    @GetMapping("/api/attachments/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, Authentication authentication) {
        DownloadedFile file = attachmentService.download(id, actor(authentication));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.originalName(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(file.resource());
    }

    @DeleteMapping("/api/attachments/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, Authentication authentication) {
        attachmentService.delete(id, actor(authentication));
        return ApiResponse.ok("Attachment deleted", null);
    }

    private User actor(Authentication authentication) {
        return userService.getByEmail(authentication.getName());
    }
}