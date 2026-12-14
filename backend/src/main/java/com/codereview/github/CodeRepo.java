package com.codereview.github;

import com.codereview.common.BaseEntity;
import com.codereview.project.Project;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "repositories")
@Getter
@Setter
@NoArgsConstructor
public class CodeRepo extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "github_repo_id", nullable = false)
    private Long githubRepoId;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "default_branch", length = 100)
    private String defaultBranch;

    @Column(name = "html_url", nullable = false, length = 255)
    private String htmlUrl;

    @Column(name = "is_private", nullable = false)
    private boolean privateRepo;

    public CodeRepo(Project project, long githubRepoId, String fullName, String name,
                    String defaultBranch, String htmlUrl, boolean privateRepo) {
        this.project = project;
        this.githubRepoId = githubRepoId;
        this.fullName = fullName;
        this.name = name;
        this.defaultBranch = defaultBranch;
        this.htmlUrl = htmlUrl;
        this.privateRepo = privateRepo;
    }
}