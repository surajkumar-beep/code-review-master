package com.codereview.history;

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
@Table(name = "review_history")
@Getter
@Setter
@NoArgsConstructor
public class ReviewHistory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_request_id", nullable = false)
    private ReviewRequest reviewRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 40)
    private HistoryEventType eventType;

    @Column(nullable = false, length = 500)
    private String summary;

    public ReviewHistory(ReviewRequest reviewRequest, User actor, HistoryEventType eventType, String summary) {
        this.reviewRequest = reviewRequest;
        this.actor = actor;
        this.eventType = eventType;
        this.summary = summary.length() > 500 ? summary.substring(0, 500) : summary;
    }
}