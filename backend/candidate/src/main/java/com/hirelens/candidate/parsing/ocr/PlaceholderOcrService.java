package com.hirelens.candidate.parsing.ocr;

import com.hirelens.candidate.config.ResumeStorageProperties;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PlaceholderOcrService implements OcrService {

    private static final Logger log = LoggerFactory.getLogger(PlaceholderOcrService.class);

    private final ResumeStorageProperties properties;

    public PlaceholderOcrService(ResumeStorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean isAvailable() {
        return properties.getParsing().getOcr().isPlaceholderEnabled();
    }

    @Override
    public Optional<String> extractText(byte[] content, String contentType, String fileName) {
        if (!isAvailable()) {
            log.debug("OCR placeholder disabled for file {}", fileName);
            return Optional.empty();
        }
        log.info("OCR placeholder invoked for scanned resume file {}", fileName);
        return Optional.of(
                "[OCR placeholder] Extracted text from scanned resume '" + fileName + "'");
    }
}
