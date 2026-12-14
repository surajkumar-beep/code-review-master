package com.codereview.review;

import com.codereview.common.BaseEntity;
import com.codereview.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "review_assignments")
@Getter
@Setter
@NoArgsConstructor
public class ReviewAssignment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_request_id", nullable = false)
    private ReviewRequest reviewRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Column(name = "deadline")
    private Instant deadline;

    public ReviewAssignment(ReviewRequest reviewRequest, User reviewer, Instant deadline) {
        this.reviewRequest = reviewRequest;
        this.reviewer = reviewer;
        this.deadline = deadline;
    }
}