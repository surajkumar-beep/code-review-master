package com.codereview.review;

import com.codereview.common.BaseEntity;
import com.codereview.github.CodeRepo;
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
@Table(name = "review_requests")
@Getter
@Setter
@NoArgsConstructor
public class ReviewRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repository_id", nullable = false)
    private CodeRepo repository;

    @Column(name = "pull_number", nullable = false)
    private int pullNumber;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "author_login", nullable = false, length = 100)
    private String authorLogin;

    @Column(name = "source_branch", length = 150)
    private String sourceBranch;

    @Column(name = "target_branch", length = 150)
    private String targetBranch;

    @Column(name = "html_url", nullable = false, length = 255)
    private String htmlUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReviewStatus status = ReviewStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    public ReviewRequest(CodeRepo repository, int pullNumber, User createdBy) {
        this.repository = repository;
        this.pullNumber = pullNumber;
        this.createdBy = createdBy;
    }
}