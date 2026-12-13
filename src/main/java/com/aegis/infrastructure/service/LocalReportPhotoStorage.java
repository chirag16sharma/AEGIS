package com.aegis.infrastructure.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/** Stores validated report photos on the configured local filesystem. */
@Service
public class LocalReportPhotoStorage {
    private static final Map<String, String> ALLOWED_EXTENSIONS = Map.of(
            "jpg", "jpg", "jpeg", "jpeg", "png", "png", "webp", "webp");

    private final Path root;

    public LocalReportPhotoStorage(@Value("${app.uploads.dir:./uploads/reports/}") String uploadsDirectory) {
        this.root = Path.of(uploadsDirectory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile photo) {
        String originalExtension = StringUtils.getFilenameExtension(photo.getOriginalFilename());
        String extension = originalExtension == null ? null : ALLOWED_EXTENSIONS.get(originalExtension.toLowerCase(Locale.ROOT));
        if (extension == null) throw new IllegalArgumentException("Photo extension was not validated");
        String filename = UUID.randomUUID() + "." + extension;
        Path target = root.resolve(filename).normalize();
        if (!target.startsWith(root)) throw new IllegalArgumentException("Invalid generated photo path");
        try {
            Files.createDirectories(root);
            try (var input = photo.getInputStream()) {
                Files.copy(input, target);
            }
            return filename;
        } catch (IOException exception) {
            throw new PhotoStorageException("Could not store report photo", exception);
        }
    }

    public void delete(String filename) {
        if (filename == null) return;
        try {
            Files.deleteIfExists(root.resolve(filename).normalize());
        } catch (IOException ignored) {
            // Best effort cleanup; preserve the original persistence error.
        }
    }
}
