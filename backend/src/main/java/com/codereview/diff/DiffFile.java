package com.codereview.diff;

import java.util.List;

public record DiffFile(
        String filename,
        String status,
        int additions,
        int deletions,
        List<DiffLine> lines
) {
}