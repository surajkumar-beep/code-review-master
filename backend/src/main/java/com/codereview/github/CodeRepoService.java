package com.codereview.github;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.project.Project;
import com.codereview.project.ProjectService;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CodeRepoService {

    private static final Set<String> PULL_STATES = Set.of("open", "closed", "all");

    private final CodeRepoRepository repoRepository;
    private final ProjectService projectService;
    private final GithubAccountService githubAccountService;
    private final GithubClient githubClient;

    @Transactional
    public CodeRepo importRepository(Long projectId, String fullName, User actor) {
        Project project = projectService.findManageable(projectId, actor);
        String token = githubAccountService.requireToken(actor);
        GithubClient.GithubRepo remote = githubClient.fetchRepository(token, fullName.trim());

        if (repoRepository.existsByProjectIdAndGithubRepoId(projectId, remote.id())) {
            throw new BusinessException(HttpStatus.CONFLICT, "This repository is already imported into the project");
        }

        return repoRepository.save(new CodeRepo(
                project,
                remote.id(),
                remote.fullName(),
                remote.name(),
                remote.defaultBranch(),
                remote.htmlUrl(),
                remote.privateRepo()
        ));
    }

    @Transactional(readOnly = true)
    public List<CodeRepo> listForProject(Long projectId, User actor) {
        projectService.findAccessible(projectId, actor);
        return repoRepository.findByProjectId(projectId);
    }

    @Transactional(readOnly = true)
    public CodeRepo get(Long repoId, User actor) {
        CodeRepo repo = findRepo(repoId);
        projectService.findAccessible(repo.getProject().getId(), actor);
        return repo;
    }

    @Transactional
    public void remove(Long projectId, Long repoId, User actor) {
        projectService.findManageable(projectId, actor);
        CodeRepo repo = findRepo(repoId);
        if (!repo.getProject().getId().equals(projectId)) {
            throw new ResourceNotFoundException("Repository", repoId);
        }
        repoRepository.delete(repo);
    }

    public List<GithubClient.GithubRepo> availableRepositories(User actor) {
        return githubClient.listRepositories(githubAccountService.requireToken(actor));
    }

    public List<GithubClient.GithubBranch> branches(Long repoId, User actor) {
        CodeRepo repo = get(repoId, actor);
        return githubClient.listBranches(githubAccountService.requireToken(actor), repo.getFullName());
    }

    public List<GithubClient.GithubCommit> commits(Long repoId, String branch, User actor) {
        CodeRepo repo = get(repoId, actor);
        return githubClient.listCommits(githubAccountService.requireToken(actor), repo.getFullName(), branch);
    }

    public List<GithubClient.GithubPullRequest> pullRequests(Long repoId, String state, User actor) {
        CodeRepo repo = get(repoId, actor);
        return githubClient.listPullRequests(
                githubAccountService.requireToken(actor), repo.getFullName(), normalizeState(state));
    }

    private CodeRepo findRepo(Long repoId) {
        return repoRepository.findById(repoId)
                .orElseThrow(() -> new ResourceNotFoundException("Repository", repoId));
    }

    private String normalizeState(String state) {
        String value = state == null ? "open" : state.trim().toLowerCase(Locale.ROOT);
        if (!PULL_STATES.contains(value)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "state must be open, closed or all");
        }
        return value;
    }
}