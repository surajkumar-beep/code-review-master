package com.codereview.attachment;

import com.codereview.attachment.dto.AttachmentResponse;
import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewComment;
import com.codereview.review.ReviewCommentRepository;
import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private static final long MAX_BYTES = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "png", "jpg", "jpeg", "gif", "webp", "txt", "md", "log", "json", "zip");

    private final AttachmentRepository attachmentRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ReviewCommentRepository reviewCommentRepository;
    private final ProjectService projectService;
    private final AttachmentStorage storage;

    @Transactional
    public AttachmentResponse upload(Long reviewRequestId, Long commentId, MultipartFile file, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);

        if (file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Please select a file");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BusinessException(HttpStatus.CONTENT_TOO_LARGE, "File exceeds the 10 MB limit");
        }

        String originalName = cleanName(file.getOriginalFilename());
        String extension = extensionOf(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Only PDF, image, text, JSON or ZIP files are allowed");
        }

        ReviewComment comment = null;
        if (commentId != null) {
            comment = reviewCommentRepository.findById(commentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", commentId));
            if (!comment.getReviewRequest().getId().equals(reviewRequestId)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "Comment does not belong to this review");
            }
        }

        String storedName = storage.save(file, extension);
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        Attachment attachment = new Attachment(
                request,
                comment,
                actor,
                originalName,
                storedName,
                truncate(contentType, 100),
                file.getSize()
        );
        return AttachmentResponse.from(attachmentRepository.save(attachment));
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> list(Long reviewRequestId, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        return attachmentRepository.findByReviewRequestIdOrderByIdAsc(reviewRequestId).stream()
                .map(AttachmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DownloadedFile download(Long id, User actor) {
        Attachment attachment = find(id);
        projectService.findAccessible(attachment.getReviewRequest().getRepository().getProject().getId(), actor);
        return new DownloadedFile(storage.load(attachment.getStoredName()), attachment.getOriginalName());
    }

    @Transactional
    public void delete(Long id, User actor) {
        Attachment attachment = find(id);
        Long projectId = attachment.getReviewRequest().getRepository().getProject().getId();
        projectService.findAccessible(projectId, actor);
        if (!attachment.getUploadedBy().getId().equals(actor.getId())) {
            projectService.findManageable(projectId, actor);
        }
        String storedName = attachment.getStoredName();
        attachmentRepository.delete(attachment);
        storage.delete(storedName);
    }

    private Attachment find(Long id) {
        return attachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment", id));
    }

    private ReviewRequest findRequest(Long id) {
        return reviewRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", id));
    }

    private String cleanName(String raw) {
        String name = raw == null ? "" : raw.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).trim();
        if (name.isEmpty()) {
            name = "file";
        }
        return truncate(name, 255);
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            return "";
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }
}