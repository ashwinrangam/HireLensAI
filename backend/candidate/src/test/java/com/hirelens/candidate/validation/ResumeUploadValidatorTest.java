package com.hirelens.candidate.validation;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.common.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class ResumeUploadValidatorTest {

    private ResumeUploadValidator validator;

    @BeforeEach
    void setUp() {
        ResumeStorageProperties properties = new ResumeStorageProperties();
        properties.setMaxFileSizeBytes(1024);
        validator = new ResumeUploadValidator(properties);
    }

    @Test
    void rejectsEmptyFile() {
        MockMultipartFile file =
                new MockMultipartFile("file", "resume.pdf", "application/pdf", new byte[0]);

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("required");
    }

    @Test
    void rejectsOversizedFile() {
        MockMultipartFile file =
                new MockMultipartFile("file", "resume.pdf", "application/pdf", new byte[2048]);

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("maximum size");
    }

    @Test
    void rejectsUnsupportedExtension() {
        MockMultipartFile file =
                new MockMultipartFile("file", "resume.txt", "text/plain", "hello".getBytes());

        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Unsupported resume file type");
    }

    @Test
    void acceptsValidPdf() {
        MockMultipartFile file =
                new MockMultipartFile(
                        "file", "resume.pdf", "application/pdf", "pdf-content".getBytes());

        var validated = validator.validate(file);

        assert validated.fileName().equals("resume.pdf");
    }
}
