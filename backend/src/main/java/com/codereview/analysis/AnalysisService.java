package com.codereview.analysis;

import com.codereview.common.exception.BusinessException;
import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.diff.DiffFile;
import com.codereview.diff.DiffLine;
import com.codereview.diff.DiffService;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private static final int LONG_LINE = 120;
    private static final int MAX_AI_CHARS = 12000;
    private static final int MAX_MESSAGE = 2000;

    private final AnalysisFindingRepository findingRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;
    private final DiffService diffService;
    private final AiReviewClient aiReviewClient;

    @Transactional
    public List<AnalysisFindingResponse> runRules(Long reviewRequestId, User actor) {
        ReviewRequest request = findAccessibleRequest(reviewRequestId, actor);

        findingRepository.deleteByReviewRequestIdAndSource(reviewRequestId, AnalysisSource.RULE);
        List<AnalysisFinding> findings = new ArrayList<>();
        for (DiffFile file : diffService.filesFor(reviewRequestId, actor)) {
            for (DiffLine line : file.lines()) {
                if (!"ADDED".equals(line.type())) {
                    continue;
                }
                String text = line.content();
                if (text.length() > LONG_LINE) {
                    findings.add(new AnalysisFinding(request, file.filename(), line.newLine(),
                            AnalysisCategory.QUALITY, AnalysisSeverity.INFO,
                            "Line is longer than " + LONG_LINE + " characters", AnalysisSource.RULE));
                }
                for (CodeRules.CodeRule rule : CodeRules.ALL) {
                    if (rule.pattern().matcher(text).find()) {
                        findings.add(new AnalysisFinding(request, file.filename(), line.newLine(),
                                rule.category(), rule.severity(), rule.message(), AnalysisSource.RULE));
                    }
                }
            }
        }
        return findingRepository.saveAll(findings).stream()
                .map(AnalysisFindingResponse::from)
                .toList();
    }

    @Transactional
    public List<AnalysisFindingResponse> runAi(Long reviewRequestId, User actor) {
        ReviewRequest request = findAccessibleRequest(reviewRequestId, actor);
        if (!aiReviewClient.isEnabled()) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE,
                    "AI review is not configured. Add an API key and set app.ai.enabled=true");
        }

        String code = addedCode(reviewRequestId, actor);
        if (code.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "No added lines to review");
        }

        String review = aiReviewClient.review(code);
        findingRepository.deleteByReviewRequestIdAndSource(reviewRequestId, AnalysisSource.AI);
        AnalysisFinding finding = new AnalysisFinding(request, null, null,
                AnalysisCategory.QUALITY, AnalysisSeverity.INFO,
                truncate(review.isBlank() ? "No issues reported" : review), AnalysisSource.AI);
        return List.of(AnalysisFindingResponse.from(findingRepository.save(finding)));
    }

    @Transactional(readOnly = true)
    public List<AnalysisFindingResponse> list(Long reviewRequestId, User actor) {
        findAccessibleRequest(reviewRequestId, actor);
        return findingRepository.findByReviewRequestIdOrderByIdAsc(reviewRequestId).stream()
                .map(AnalysisFindingResponse::from)
                .toList();
    }

    private String addedCode(Long reviewRequestId, User actor) {
        StringBuilder builder = new StringBuilder();
        for (DiffFile file : diffService.filesFor(reviewRequestId, actor)) {
            for (DiffLine line : file.lines()) {
                if ("ADDED".equals(line.type())) {
                    builder.append(file.filename()).append(':').append(line.newLine())
                            .append("  ").append(line.content()).append('\n');
                }
            }
        }
        return builder.length() > MAX_AI_CHARS ? builder.substring(0, MAX_AI_CHARS) : builder.toString();
    }

    private ReviewRequest findAccessibleRequest(Long reviewRequestId, User actor) {
        ReviewRequest request = reviewRequestRepository.findById(reviewRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", reviewRequestId));
        projectService.findAccessible(request.getRepository().getProject().getId(), actor);
        return request;
    }

    private String truncate(String value) {
        return value.length() <= MAX_MESSAGE ? value : value.substring(0, MAX_MESSAGE);
    }
}