package com.codereview.review.dto;

import com.codereview.review.ChatMessage;

import java.time.Instant;

public record ChatMessageResponse(
        Long id,
        Long reviewRequestId,
        Long authorId,
        String authorName,
        String body,
        Instant createdAt
) {

    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getReviewRequest().getId(),
                message.getAuthor().getId(),
                message.getAuthor().getFullName(),
                message.getBody(),
                message.getCreatedAt()
        );
    }
}