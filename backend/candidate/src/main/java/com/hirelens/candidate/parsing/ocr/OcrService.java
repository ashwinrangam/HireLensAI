package com.hirelens.candidate.parsing.ocr;

import java.util.Optional;

public interface OcrService {

    boolean isAvailable();

    Optional<String> extractText(byte[] content, String contentType, String fileName);
}
