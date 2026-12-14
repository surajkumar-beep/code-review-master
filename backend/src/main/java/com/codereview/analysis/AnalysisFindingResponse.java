package com.codereview.analysis;

import java.time.Instant;

public record AnalysisFindingResponse(
        Long id,
        Long reviewRequestId,
        String filePath,
        Integer line,
        AnalysisCategory category,
        AnalysisSeverity severity,
        String message,
        AnalysisSource source,
        Instant createdAt
) {

    public static AnalysisFindingResponse from(AnalysisFinding finding) {
        return new AnalysisFindingResponse(
                finding.getId(),
                finding.getReviewRequest().getId(),
                finding.getFilePath(),
                finding.getLineNumber(),
                finding.getCategory(),
                finding.getSeverity(),
                finding.getMessage(),
                finding.getSource(),
                finding.getCreatedAt()
        );
    }
}