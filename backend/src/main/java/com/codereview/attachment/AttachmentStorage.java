package com.codereview.attachment;

import com.codereview.common.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Slf4j
@Component
public class AttachmentStorage {

    private final Path root;

    public AttachmentStorage(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Path.of(uploadDir, "attachments").toAbsolutePath().normalize();
    }

    public String save(MultipartFile file, String extension) {
        String storedName = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(root);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, resolve(storedName));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not store attachment", e);
        }
        return storedName;
    }

    public Resource load(String storedName) {
        Path path = resolve(storedName);
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Attachment file", storedName);
        }
        return new FileSystemResource(path);
    }

    public void delete(String storedName) {
        try {
            Files.deleteIfExists(resolve(storedName));
        } catch (IOException e) {
            log.warn("Could not delete attachment file {}", storedName, e);
        }
    }

    private Path resolve(String storedName) {
        Path path = root.resolve(storedName).normalize();
        if (!path.startsWith(root)) {
            throw new IllegalArgumentException("Invalid file name");
        }
        return path;
    }
}