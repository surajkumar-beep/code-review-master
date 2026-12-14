package com.codereview.notification;

import com.codereview.common.BaseEntity;
import com.codereview.review.ReviewRequest;
import com.codereview.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class Notification extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type;

    @Column(nullable = false, length = 500)
    private String message;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_request_id")
    private ReviewRequest reviewRequest;

    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    public Notification(User recipient, NotificationType type, String message, ReviewRequest reviewRequest) {
        this.recipient = recipient;
        this.type = type;
        this.message = message;
        this.reviewRequest = reviewRequest;
    }
}