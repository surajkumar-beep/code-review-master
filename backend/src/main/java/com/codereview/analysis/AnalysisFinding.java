package com.codereview.analysis;

import com.codereview.common.BaseEntity;
import com.codereview.review.ReviewRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "analysis_findings")
@Getter
@Setter
@NoArgsConstructor
public class AnalysisFinding extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_request_id", nullable = false)
    private ReviewRequest reviewRequest;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnalysisCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnalysisSeverity severity;

    @Column(nullable = false, length = 2000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnalysisSource source;

    public AnalysisFinding(ReviewRequest reviewRequest, String filePath, Integer lineNumber,
                           AnalysisCategory category, AnalysisSeverity severity,
                           String message, AnalysisSource source) {
        this.reviewRequest = reviewRequest;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.category = category;
        this.severity = severity;
        this.message = message;
        this.source = source;
    }
}