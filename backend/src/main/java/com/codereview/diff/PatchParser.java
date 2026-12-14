package com.codereview.diff;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PatchParser {

    private static final Pattern HUNK_HEADER = Pattern.compile("^@@ -(\\d+)(?:,\\d+)? \\+(\\d+)(?:,\\d+)? @@");

    public List<DiffLine> parse(String patch) {
        List<DiffLine> lines = new ArrayList<>();
        if (patch == null || patch.isEmpty()) {
            return lines;
        }

        int oldLine = 0;
        int newLine = 0;
        for (String raw : patch.split("\n", -1)) {
            Matcher header = HUNK_HEADER.matcher(raw);
            if (header.find()) {
                oldLine = Integer.parseInt(header.group(1));
                newLine = Integer.parseInt(header.group(2));
            } else if (raw.startsWith("+")) {
                lines.add(new DiffLine("ADDED", null, newLine++, raw.substring(1)));
            } else if (raw.startsWith("-")) {
                lines.add(new DiffLine("REMOVED", oldLine++, null, raw.substring(1)));
            } else if (raw.startsWith(" ")) {
                lines.add(new DiffLine("CONTEXT", oldLine++, newLine++, raw.substring(1)));
            }
        }
        return lines;
    }
}