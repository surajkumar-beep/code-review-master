package com.codereview.diff;

public record DiffLine(String type, Integer oldLine, Integer newLine, String content) {
}