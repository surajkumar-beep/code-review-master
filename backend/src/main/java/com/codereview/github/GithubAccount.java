package com.codereview.github;

import com.codereview.common.BaseEntity;
import com.codereview.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Convert;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "github_accounts")
@Getter
@Setter
@NoArgsConstructor
public class GithubAccount extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "github_login", nullable = false, length = 100)
    private String githubLogin;

    @Column(name = "github_user_id", nullable = false)
    private Long githubUserId;

    @Convert(converter = TokenConverter.class)
    @Column(name = "access_token", nullable = false, length = 255)
    private String accessToken;

    @Column(name = "connected_at", nullable = false)
    private Instant connectedAt;

    public GithubAccount(User user) {
        this.user = user;
    }
}