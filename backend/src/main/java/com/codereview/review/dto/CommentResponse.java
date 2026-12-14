package com.codereview.review.dto;

import com.codereview.review.ReviewComment;
import com.codereview.review.ReviewCommentSide;

import java.time.Instant;

public record CommentResponse(
        Long id,
        Long reviewRequestId,
        Long authorId,
        String authorName,
        String filePath,
        ReviewCommentSide side,
        int line,
        String body,
        String suggestedCode,
        Long parentId,
        boolean resolved,
        Instant createdAt
) {

    public static CommentResponse from(ReviewComment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getReviewRequest().getId(),
                comment.getAuthor().getId(),
                comment.getAuthor().getFullName(),
                comment.getFilePath(),
                comment.getSide(),
                comment.getLineNumber(),
                comment.getBody(),
                comment.getSuggestedCode(),
                comment.getParent() == null ? null : comment.getParent().getId(),
                comment.isResolved(),
                comment.getCreatedAt()
        );
    }
}