package com.hirelens.candidate.validation;

import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.entity.ResumeFileType;
import com.hirelens.common.exception.BusinessException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ResumeUploadValidator {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "doc", "docx");

    private static final Map<String, ResumeFileType> EXTENSION_TO_TYPE =
            Map.of(
                    "pdf", ResumeFileType.PDF,
                    "doc", ResumeFileType.DOC,
                    "docx", ResumeFileType.DOCX);

    private static final Map<String, Set<String>> ALLOWED_CONTENT_TYPES =
            Map.of(
                    "pdf", Set.of("application/pdf"),
                    "doc", Set.of("application/msword"),
                    "docx",
                            Set.of(
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"));

    private final ResumeStorageProperties properties;

    public ResumeUploadValidator(ResumeStorageProperties properties) {
        this.properties = properties;
    }

    public ValidatedResumeFile validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Resume file is required");
        }

        if (file.getSize() > properties.getMaxFileSizeBytes()) {
            throw new BusinessException(
                    "Resume file exceeds maximum size of "
                            + properties.getMaxFileSizeBytes()
                            + " bytes");
        }

        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename)) {
            throw new BusinessException("Resume file name is required");
        }

        String extension = extractExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(
                    "Unsupported resume file type. Allowed types: PDF, DOC, DOCX");
        }

        String contentType = file.getContentType();
        if (StringUtils.hasText(contentType)) {
            Set<String> allowedTypes = ALLOWED_CONTENT_TYPES.get(extension);
            if (allowedTypes != null
                    && !allowedTypes.contains(contentType.toLowerCase(Locale.ROOT))) {
                throw new BusinessException(
                        "Resume file content type does not match file extension");
            }
        }

        ResumeFileType fileType = EXTENSION_TO_TYPE.get(extension);
        return new ValidatedResumeFile(sanitizeFileName(originalFilename), fileType, contentType);
    }

    private String extractExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            throw new BusinessException("Resume file must include a valid extension");
        }
        return filename.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String sanitizeFileName(String filename) {
        return filename.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }

    public record ValidatedResumeFile(
            String fileName, ResumeFileType fileType, String contentType) {}
}
