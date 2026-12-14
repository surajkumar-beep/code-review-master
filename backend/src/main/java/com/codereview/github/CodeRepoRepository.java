package com.codereview.github;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeRepoRepository extends JpaRepository<CodeRepo, Long> {

    List<CodeRepo> findByProjectId(Long projectId);

    boolean existsByProjectIdAndGithubRepoId(Long projectId, Long githubRepoId);
}