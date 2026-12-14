package com.codereview.attachment;

import org.springframework.core.io.Resource;

public record DownloadedFile(Resource resource, String originalName) {
}