package com.aegis.infrastructure.validation;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

@Component
public class ReportPhotoValidator implements ConstraintValidator<ValidReportPhoto, MultipartFile> {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Map<String, String> MIME_BY_EXTENSION = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png", "webp", "image/webp");

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) return true;
        if (file.getSize() > MAX_BYTES) {
            return invalid(context, "Photo must not exceed 5 MiB");
        }

        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (extension == null) return invalid(context, "Photo filename must have a .jpg, .jpeg, .png, or .webp extension");
        String ext = extension.toLowerCase(Locale.ROOT);
        String expectedMime = MIME_BY_EXTENSION.get(ext);
        String actualMime = file.getContentType();
        if (expectedMime == null || actualMime == null
                || !expectedMime.equalsIgnoreCase(actualMime.split(";", 2)[0].trim())) {
            return invalid(context, "Photo MIME type and file extension must match JPEG, PNG, or WebP");
        }

        try {
            byte[] header;
            try (var input = file.getInputStream()) {
                header = input.readNBytes(12);
            }
            if (!hasMatchingSignature(ext, header)) {
                return invalid(context, "Photo content does not match its declared image type");
            }
        } catch (IOException exception) {
            return invalid(context, "Photo could not be read");
        }
        return true;
    }

    private boolean invalid(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        return false;
    }

    private boolean hasMatchingSignature(String extension, byte[] header) {
        return switch (extension) {
            case "jpg", "jpeg" -> header.length >= 3 && unsigned(header[0]) == 0xff
                    && unsigned(header[1]) == 0xd8 && unsigned(header[2]) == 0xff;
            case "png" -> header.length >= 8 && unsigned(header[0]) == 0x89 && header[1] == 'P'
                    && header[2] == 'N' && header[3] == 'G' && unsigned(header[4]) == 0x0d
                    && unsigned(header[5]) == 0x0a && unsigned(header[6]) == 0x1a && unsigned(header[7]) == 0x0a;
            case "webp" -> header.length >= 12 && ascii(header, 0, 4).equals("RIFF")
                    && ascii(header, 8, 4).equals("WEBP");
            default -> false;
        };
    }

    private int unsigned(byte value) { return value & 0xff; }

    private String ascii(byte[] bytes, int offset, int length) {
        return new String(bytes, offset, length, java.nio.charset.StandardCharsets.US_ASCII);
    }
}
