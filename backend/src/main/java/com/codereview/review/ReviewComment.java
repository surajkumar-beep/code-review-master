package com.codereview.review;

import com.codereview.common.BaseEntity;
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
@Table(name = "review_comments")
@Getter
@Setter
@NoArgsConstructor
public class ReviewComment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_request_id", nullable = false)
    private ReviewRequest reviewRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ReviewCommentSide side;

    @Column(name = "line_number", nullable = false)
    private int lineNumber;

    @Column(nullable = false, length = 2000)
    private String body;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ReviewComment parent;

    @Column(nullable = false)
    private boolean resolved;

    @Column(name = "suggested_code", length = 4000)
    private String suggestedCode;

    public ReviewComment(ReviewRequest reviewRequest, User author, String filePath,
                         ReviewCommentSide side, int lineNumber, String body) {
        this.reviewRequest = reviewRequest;
        this.author = author;
        this.filePath = filePath;
        this.side = side;
        this.lineNumber = lineNumber;
        this.body = body;
    }
}