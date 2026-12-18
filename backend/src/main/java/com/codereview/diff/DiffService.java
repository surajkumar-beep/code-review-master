package com.codereview.diff;

import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.github.GithubAccountService;
import com.codereview.github.GithubClient;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DiffService {

    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;
    private final GithubAccountService githubAccountService;
    private final GithubClient githubClient;
    private final PatchParser patchParser;

    @Transactional(readOnly = true)
    public List<DiffFile> filesFor(Long reviewRequestId, User actor) {
        ReviewRequest request = reviewRequestRepository.findById(reviewRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", reviewRequestId));
        Long projectId = request.getRepository().getProject().getId();
        projectService.findAccessible(projectId, actor);

        String token = githubAccountService.requireTokenForProject(actor, projectId);
        return githubClient.listPullFiles(token, request.getRepository().getFullName(), request.getPullNumber())
                .stream()
                .map(file -> new DiffFile(
                        file.filename(),
                        file.status(),
                        file.additions(),
                        file.deletions(),
                        patchParser.parse(file.patch())))
                .toList();
    }
}