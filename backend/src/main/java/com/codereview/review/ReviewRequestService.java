package com.codereview.review;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.github.CodeRepo;
import com.codereview.github.CodeRepoService;
import com.codereview.github.GithubAccountService;
import com.codereview.github.GithubClient;
import com.codereview.project.ProjectMemberRepository;
import com.codereview.project.ProjectService;
import com.codereview.review.dto.AssignReviewerRequest;
import com.codereview.review.dto.ReviewRequestResponse;
import com.codereview.review.dto.ReviewerResponse;
import com.codereview.user.User;
import com.codereview.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewRequestService {

    private final ReviewRequestRepository reviewRequestRepository;
    private final ReviewAssignmentRepository assignmentRepository;
    private final ProjectMemberRepository memberRepository;
    private final ProjectService projectService;
    private final CodeRepoService codeRepoService;
    private final GithubAccountService githubAccountService;
    private final GithubClient githubClient;
    private final UserService userService;
    private final ReviewDecisionService reviewDecisionService;

    @Transactional
    public ReviewRequestResponse create(Long repoId, int pullNumber, User actor) {
        CodeRepo repo = codeRepoService.get(repoId, actor);
        if (reviewRequestRepository.existsByRepositoryIdAndPullNumber(repoId, pullNumber)) {
            throw new BusinessException(HttpStatus.CONFLICT, "A review request already exists for this pull request");
        }
        String token = githubAccountService.requireToken(actor);
        GithubClient.GithubPullRequest pr = githubClient.fetchPullRequest(token, repo.getFullName(), pullNumber);

        ReviewRequest request = new ReviewRequest(repo, pullNumber, actor);
        applyPullRequest(request, pr);
        ReviewRequest saved = reviewRequestRepository.save(request);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewRequestResponse> listForProject(Long projectId, ReviewStatus status, User actor) {
        projectService.findAccessible(projectId, actor);
        List<ReviewRequest> requests = status == null
                ? reviewRequestRepository.findByRepositoryProjectId(projectId)
                : reviewRequestRepository.findByRepositoryProjectIdAndStatus(projectId, status);
        return requests.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReviewRequestResponse get(Long id, User actor) {
        ReviewRequest request = find(id);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        return toResponse(request);
    }

    @Transactional
    public ReviewRequestResponse refresh(Long id, User actor) {
        ReviewRequest request = find(id);
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        String token = githubAccountService.requireTokenForProject(actor,
                request.getRepository().getProject().getId());
        GithubClient.GithubPullRequest pr = githubClient.fetchPullRequest(
                token, request.getRepository().getFullName(), request.getPullNumber());
        applyPullRequest(request, pr);
        return toResponse(request);
    }

    @Transactional
    public ReviewRequestResponse assignReviewer(Long id, AssignReviewerRequest body, User actor) {
        ReviewRequest request = find(id);
        Long projectId = request.getRepository().getProject().getId();
        projectService.findManageable(projectId, actor);

        User reviewer = userService.getById(body.userId());
        if (!memberRepository.existsByProjectIdAndUserId(projectId, reviewer.getId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Reviewer must be a member of the project");
        }
        if (request.getCreatedBy().getId().equals(reviewer.getId())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "The author cannot be assigned as a reviewer");
        }
        if (body.deadline() != null && !body.deadline().isAfter(Instant.now())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Deadline must be in the future");
        }
        if (assignmentRepository.existsByReviewRequestIdAndReviewerId(id, reviewer.getId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "This reviewer is already assigned");
        }

        assignmentRepository.save(new ReviewAssignment(request, reviewer, body.deadline()));
        return toResponse(request);
    }

    @Transactional
    public ReviewRequestResponse removeReviewer(Long id, Long userId, User actor) {
        ReviewRequest request = find(id);
        projectService.findManageable(request.getRepository().getProject().getId(), actor);

        ReviewAssignment assignment = assignmentRepository.findByReviewRequestIdAndReviewerId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer assignment", userId));
        assignmentRepository.delete(assignment);
        reviewDecisionService.dropDecision(request, userId);
        return toResponse(request);
    }

    @Transactional(readOnly = true)
    public ReviewRequest requestOf(Long id) {
        return find(id);
    }

    private ReviewRequest find(Long id) {
        return reviewRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", id));
    }

    private ReviewRequestResponse toResponse(ReviewRequest request) {
        List<ReviewerResponse> reviewers = assignmentRepository.findByReviewRequestId(request.getId()).stream()
                .map(ReviewerResponse::from)
                .toList();
        return ReviewRequestResponse.from(request, reviewers);
    }

    private void applyPullRequest(ReviewRequest request, GithubClient.GithubPullRequest pr) {
        request.setTitle(pr.title());
        request.setAuthorLogin(pr.user() == null ? "unknown" : pr.user().login());
        request.setSourceBranch(branchName(pr.head()));
        request.setTargetBranch(branchName(pr.base()));
        request.setHtmlUrl(pr.htmlUrl());
        request.setStatus(resolveStatus(pr, request.getStatus()));
    }

    private String branchName(GithubClient.GithubRef ref) {
        return ref == null ? null : ref.ref();
    }

    private ReviewStatus resolveStatus(GithubClient.GithubPullRequest pr, ReviewStatus current) {
        if (pr.mergedAt() != null) {
            return ReviewStatus.MERGED;
        }
        if ("closed".equalsIgnoreCase(pr.state())) {
            return ReviewStatus.CLOSED;
        }
        if (current == ReviewStatus.MERGED || current == ReviewStatus.CLOSED) {
            return ReviewStatus.OPEN;
        }
        return current;
    }
}