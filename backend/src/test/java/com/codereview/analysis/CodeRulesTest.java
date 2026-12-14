package com.codereview.analysis;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CodeRulesTest {

    private List<CodeRules.CodeRule> matchesFor(String line) {
        return CodeRules.ALL.stream()
                .filter(rule -> rule.pattern().matcher(line).find())
                .toList();
    }

    @Test
    void flagsHardCodedPassword() {
        assertThat(matchesFor("String password = \"secret123\";"))
                .anyMatch(rule -> rule.severity() == AnalysisSeverity.ERROR);
    }

    @Test
    void flagsDebugOutput() {
        assertThat(matchesFor("System.out.println(\"debug\");")).isNotEmpty();
    }

    @Test
    void cleanLineHasNoFindings() {
        assertThat(matchesFor("int total = count + 1;")).isEmpty();
    }
}