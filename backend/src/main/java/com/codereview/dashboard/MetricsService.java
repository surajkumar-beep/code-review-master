package com.codereview.dashboard;

import com.codereview.analysis.AnalysisFinding;
import com.codereview.analysis.AnalysisFindingRepository;
import com.codereview.analysis.AnalysisSeverity;
import com.codereview.review.ReviewAssignment;
import com.codereview.review.ReviewAssignmentRepository;
import com.codereview.review.ReviewDecision;
import com.codereview.review.ReviewDecisionRepository;
import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final ReviewRequestRepository reviewRequestRepository;
    private final ReviewAssignmentRepository assignmentRepository;
    private final ReviewDecisionRepository decisionRepository;
    private final AnalysisFindingRepository findingRepository;

    @Transactional(readOnly = true)
    public MetricsResponse metrics(User actor) {
        Map<Long, ReviewRequest> involved = new LinkedHashMap<>();
        for (ReviewRequest request : reviewRequestRepository.findByCreatedById(actor.getId())) {
            involved.put(request.getId(), request);
        }
        for (ReviewAssignment assignment : assignmentRepository.findByReviewerId(actor.getId())) {
            involved.putIfAbsent(assignment.getReviewRequest().getId(), assignment.getReviewRequest());
        }

        double totalHours = 0;
        int timed = 0;
        int totalScore = 0;
        int analysed = 0;

        for (ReviewRequest request : involved.values()) {
            Instant lastDecision = null;
            for (ReviewDecision decision : decisionRepository.findByReviewRequestIdOrderByIdAsc(request.getId())) {
                Instant updated = decision.getUpdatedAt();
                if (updated != null && (lastDecision == null || updated.isAfter(lastDecision))) {
                    lastDecision = updated;
                }
            }
            if (lastDecision != null && request.getCreatedAt() != null) {
                totalHours += Duration.between(request.getCreatedAt(), lastDecision).toMinutes() / 60.0;
                timed++;
            }

            List<AnalysisFinding> findings = findingRepository.findByReviewRequestIdOrderByIdAsc(request.getId());
            if (!findings.isEmpty()) {
                int penalty = 0;
                for (AnalysisFinding finding : findings) {
                    penalty += penaltyFor(finding.getSeverity());
                }
                totalScore += Math.max(0, 100 - Math.min(penalty, 100));
                analysed++;
            }
        }

        Double avgHours = timed == 0 ? null : Math.round(totalHours / timed * 10) / 10.0;
        Integer score = analysed == 0 ? null : (int) Math.round((double) totalScore / analysed);
        return new MetricsResponse(avgHours, score, timed, analysed);
    }

    private int penaltyFor(AnalysisSeverity severity) {
        return switch (severity) {
            case ERROR -> 10;
            case WARNING -> 4;
            case INFO -> 1;
        };
    }
}