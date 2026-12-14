package com.codereview.diff;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PatchParserTest {

    private final PatchParser parser = new PatchParser();

    @Test
    void numbersContextRemovedAndAddedLines() {
        List<DiffLine> lines = parser.parse("@@ -1,2 +1,2 @@\n keep\n-old\n+new");

        assertThat(lines).containsExactly(
                new DiffLine("CONTEXT", 1, 1, "keep"),
                new DiffLine("REMOVED", 2, null, "old"),
                new DiffLine("ADDED", null, 2, "new"));
    }

    @Test
    void emptyPatchGivesNoLines() {
        assertThat(parser.parse(null)).isEmpty();
        assertThat(parser.parse("")).isEmpty();
    }
}