package com.codereview.analysis;

import java.util.List;
import java.util.regex.Pattern;

public final class CodeRules {

    public record CodeRule(Pattern pattern, AnalysisSeverity severity, AnalysisCategory category, String message) {
    }

    public static final List<CodeRule> ALL = List.of(
            rule("\\b(TODO|FIXME)\\b", AnalysisSeverity.INFO, AnalysisCategory.QUALITY,
                    "Unfinished work marker left in code"),
            rule("System\\.out\\.print|console\\.log\\(", AnalysisSeverity.WARNING, AnalysisCategory.QUALITY,
                    "Debug output left in code"),
            rule("\\.printStackTrace\\(\\)", AnalysisSeverity.WARNING, AnalysisCategory.QUALITY,
                    "printStackTrace is not a proper error handler"),
            rule("catch\\s*\\([^)]*\\)\\s*\\{\\s*\\}", AnalysisSeverity.WARNING, AnalysisCategory.QUALITY,
                    "Empty catch block hides errors"),
            rule("[ \\t]+$", AnalysisSeverity.INFO, AnalysisCategory.QUALITY,
                    "Trailing whitespace"),
            rule("(?i)(password|passwd|secret|api[_-]?key|token)\\s*[:=]\\s*[\"'][^\"']{4,}[\"']",
                    AnalysisSeverity.ERROR, AnalysisCategory.SECURITY,
                    "Possible hard-coded credential"),
            rule("gh[pousr]_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}", AnalysisSeverity.ERROR,
                    AnalysisCategory.SECURITY, "GitHub token committed to code"),
            rule("AKIA[0-9A-Z]{16}", AnalysisSeverity.ERROR, AnalysisCategory.SECURITY,
                    "AWS access key committed to code"),
            rule("-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----", AnalysisSeverity.ERROR,
                    AnalysisCategory.SECURITY, "Private key committed to code"),
            rule("(?i)\"\\s*(select|insert|update|delete)\\b[^\"]*\"\\s*\\+", AnalysisSeverity.WARNING,
                    AnalysisCategory.SECURITY, "Possible SQL injection: query built by string concatenation"),
            rule("\\beval\\s*\\(|Runtime\\.getRuntime\\(\\)\\.exec|new ProcessBuilder", AnalysisSeverity.WARNING,
                    AnalysisCategory.SECURITY, "Code or command execution needs careful input checks"),
            rule("\\.innerHTML\\s*=", AnalysisSeverity.WARNING, AnalysisCategory.SECURITY,
                    "innerHTML can allow cross-site scripting"),
            rule("(?i)\\b(MD5|SHA-?1)\\b", AnalysisSeverity.WARNING, AnalysisCategory.SECURITY,
                    "Weak hash algorithm"),
            rule("\"http://", AnalysisSeverity.INFO, AnalysisCategory.SECURITY,
                    "Unencrypted http:// address")
    );

    private static CodeRule rule(String regex, AnalysisSeverity severity, AnalysisCategory category, String message) {
        return new CodeRule(Pattern.compile(regex), severity, category, message);
    }

    private CodeRules() {
    }
}