package com.codereview.dashboard;

import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.history.dto.DashboardResponse;
import com.codereview.history.dto.ProjectStatsResponse;
import com.codereview.project.Project;
import com.codereview.project.ProjectMemberRepository;
import com.codereview.project.ProjectRepository;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewAssignment;
import com.codereview.review.ReviewAssignmentRepository;
import com.codereview.review.ReviewDecision;
import com.codereview.review.ReviewDecisionRepository;
import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.review.ReviewStatus;
import com.codereview.review.ReviewCommentRepository;
import com.codereview.review.ReviewComment;
import com.codereview.user.GlobalRole;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ReviewAssignmentRepository assignmentRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ReviewDecisionRepository decisionRepository;
    private final ReviewCommentRepository commentRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final ProjectService projectService;

    @Transactional(readOnly = true)
    public DashboardResponse dashboard(User actor) {
        List<ReviewAssignment> assigned = assignmentRepository.findByReviewerId(actor.getId());

        List<DashboardResponse.ReviewSummary> pending = new ArrayList<>();
        long completed = 0;
        for (ReviewAssignment assignment : assigned) {
            ReviewRequest request = assignment.getReviewRequest();
            boolean decided = decisionRepository
                    .findByReviewRequestIdAndReviewerId(request.getId(), actor.getId()).isPresent();
            if (decided) {
                completed++;
            } else if (isOpen(request)) {
                pending.add(new DashboardResponse.ReviewSummary(
                        request.getId(),
                        request.getTitle(),
                        request.getStatus().name(),
                        request.getRepository().getProject().getName(),
                        request.getRepository().getName()));
            }
        }

        long createdOpen = reviewRequestRepository.findByCreatedById(actor.getId()).stream()
                .filter(this::isOpen)
                .count();

        return new DashboardResponse(pending.size(), completed, createdOpen, pending);
    }

    @Transactional(readOnly = true)
    public ProjectStatsResponse projectStats(Long projectId, User actor) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        projectService.findAccessible(projectId, actor);

        List<ReviewRequest> requests = reviewRequestRepository.findByRepositoryProjectId(projectId);

        Map<String, Long> byStatus = new HashMap<>();
        for (ReviewRequest request : requests) {
            byStatus.merge(request.getStatus().name(), 1L, Long::sum);
        }

        List<Long> hours = new ArrayList<>();
        for (ReviewRequest request : requests) {
            if (request.getStatus() == ReviewStatus.MERGED || request.getStatus() == ReviewStatus.APPROVED) {
                hours.add(Duration.between(request.getCreatedAt(), request.getUpdatedAt()).toHours());
            }
        }
        Double average = hours.isEmpty() ? null
                : hours.stream().mapToLong(Long::longValue).average().orElse(0);

        Map<Long, ProjectStatsResponse.ReviewerActivity> activity = new HashMap<>();
        for (ReviewRequest request : requests) {
            for (ReviewDecision decision : decisionRepository.findByReviewRequestIdOrderByIdAsc(request.getId())) {
                activity.computeIfAbsent(decision.getReviewer().getId(), id -> new ProjectStatsResponse.ReviewerActivity(
                        id, decision.getReviewer().getFullName(), 0, 0));
            }
        }
        List<ProjectStatsResponse.ReviewerActivity> reviewerActivity = new ArrayList<>();
        for (Long userId : activity.keySet()) {
            long decisions = 0;
            long comments = 0;
            ProjectStatsResponse.ReviewerActivity base = activity.get(userId);
            for (ReviewRequest request : requests) {
                decisions += decisionRepository.findByReviewRequestIdOrderByIdAsc(request.getId()).stream()
                        .filter(d -> d.getReviewer().getId().equals(userId)).count();
                comments += commentRepository.findByReviewRequestIdOrderByIdAsc(request.getId()).stream()
                        .filter(c -> c.getAuthor().getId().equals(userId)).count();
            }
            reviewerActivity.add(new ProjectStatsResponse.ReviewerActivity(
                    userId, base.fullName(), decisions, comments));
        }

        return new ProjectStatsResponse(
                project.getId(),
                project.getName(),
                requests.size(),
                byStatus,
                average,
                reviewerActivity);
    }

    private boolean isOpen(ReviewRequest request) {
        return request.getStatus() == ReviewStatus.OPEN || request.getStatus() == ReviewStatus.CHANGES_REQUESTED;
    }
}