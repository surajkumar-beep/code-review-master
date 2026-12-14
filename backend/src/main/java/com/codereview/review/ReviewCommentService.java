package com.codereview.review;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.diff.DiffFile;
import com.codereview.diff.DiffLine;
import com.codereview.diff.DiffService;
import com.codereview.project.ProjectService;
import com.codereview.review.dto.CommentResponse;
import com.codereview.review.dto.CreateCommentRequest;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.codereview.review.dto.CreateSuggestionRequest;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ReviewCommentService {

    private final ReviewCommentRepository commentRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;
    private final DiffService diffService;

    @Transactional
    public CommentResponse create(Long reviewRequestId, CreateCommentRequest body, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        ensureLineInDiff(reviewRequestId, body, actor);

        ReviewComment comment = new ReviewComment(
                request,
                actor,
                body.filePath().trim(),
                body.side(),
                body.line(),
                body.body().trim()
        );
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional
    public CommentResponse createSuggestion(Long reviewRequestId, CreateSuggestionRequest body, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);

        CreateCommentRequest asComment = new CreateCommentRequest(
                body.filePath(), ReviewCommentSide.RIGHT, body.line(), body.body());
        ensureLineInDiff(reviewRequestId, asComment, actor);

        ReviewComment comment = new ReviewComment(
                request,
                actor,
                body.filePath().trim(),
                ReviewCommentSide.RIGHT,
                body.line(),
                body.body().trim()
        );
        comment.setSuggestedCode(body.suggestedCode());
        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> list(Long reviewRequestId, User actor) {
        ReviewRequest request = findRequest(reviewRequestId);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        return commentRepository.findByReviewRequestIdOrderByIdAsc(reviewRequestId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public void delete(Long commentId, User actor) {
        ReviewComment comment = findComment(commentId);
        Long projectId = comment.getReviewRequest().getRepository().getProject().getId();
        projectService.findAccessible(projectId, actor);
        if (!comment.getAuthor().getId().equals(actor.getId())) {
            projectService.findManageable(projectId, actor);
        }
        commentRepository.delete(comment);
    }

    @Transactional
    public CommentResponse reply(Long commentId, String body, User actor) {
        ReviewComment target = findComment(commentId);
        projectService.findAccessible(target.getReviewRequest().getRepository().getProject().getId(), actor);

        ReviewComment root = rootOf(target);
        if (root.isResolved()) {
            throw new BusinessException(HttpStatus.CONFLICT, "This thread is resolved. Reopen it to reply");
        }

        ReviewComment reply = new ReviewComment(
                root.getReviewRequest(),
                actor,
                root.getFilePath(),
                root.getSide(),
                root.getLineNumber(),
                body.trim()
        );
        reply.setParent(root);
        return CommentResponse.from(commentRepository.save(reply));
    }

    @Transactional
    public CommentResponse setResolved(Long commentId, boolean resolved, User actor) {
        ReviewComment target = findComment(commentId);
        projectService.findAccessible(target.getReviewRequest().getRepository().getProject().getId(), actor);

        ReviewComment root = rootOf(target);
        root.setResolved(resolved);
        commentRepository.findByParentId(root.getId())
                .forEach(reply -> reply.setResolved(resolved));
        return CommentResponse.from(root);
    }

    @Transactional(readOnly = true)
    public ReviewRequest requestOf(Long reviewRequestId) {
        return findRequest(reviewRequestId);
    }

    private ReviewComment rootOf(ReviewComment comment) {
        return comment.getParent() == null ? comment : comment.getParent();
    }

    private ReviewComment findComment(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", commentId));
    }

    private void ensureLineInDiff(Long reviewRequestId, CreateCommentRequest body, User actor) {
        String filePath = body.filePath().trim();
        DiffFile file = diffService.filesFor(reviewRequestId, actor).stream()
                .filter(candidate -> candidate.filename().equals(filePath))
                .findFirst()
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                        "File is not part of this review"));

        boolean lineExists = file.lines().stream()
                .anyMatch(line -> matches(line, body.side(), body.line()));
        if (!lineExists) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Line is not part of this diff. Comment only on lines shown in the diff");
        }
    }

    private boolean matches(DiffLine line, ReviewCommentSide side, int number) {
        return side == ReviewCommentSide.RIGHT
                ? Objects.equals(line.newLine(), number)
                : Objects.equals(line.oldLine(), number);
    }

    private ReviewRequest findRequest(Long id) {
        return reviewRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", id));
    }
}