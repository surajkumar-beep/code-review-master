package com.codereview.notification;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        NotificationType type,
        String message,
        Long reviewRequestId,
        boolean read,
        Instant createdAt
) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getMessage(),
                notification.getReviewRequest() == null ? null : notification.getReviewRequest().getId(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}