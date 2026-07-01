package com.hirelens.candidate.parsing;

import com.hirelens.candidate.entity.ResumeFileType;
import com.hirelens.candidate.parsing.exception.ResumeParsingException;
import com.hirelens.candidate.parsing.model.ParsedResumeText;
import com.hirelens.candidate.parsing.ocr.OcrService;
import org.springframework.stereotype.Service;

@Service
public class ResumeDocumentParser {

    private final PdfResumeParser pdfResumeParser;
    private final DocxResumeParser docxResumeParser;
    private final OcrService ocrService;

    public ResumeDocumentParser(
            PdfResumeParser pdfResumeParser,
            DocxResumeParser docxResumeParser,
            OcrService ocrService) {
        this.pdfResumeParser = pdfResumeParser;
        this.docxResumeParser = docxResumeParser;
        this.ocrService = ocrService;
    }

    public ParsedResumeText parse(byte[] content, ResumeFileType fileType, String fileName) {
        return switch (fileType) {
            case PDF -> parsePdf(content, fileName);
            case DOCX ->
                    new ParsedResumeText(
                            ResumeTextNormalizer.normalize(
                                    docxResumeParser.extractDocxText(content)),
                            false);
            case DOC ->
                    new ParsedResumeText(
                            ResumeTextNormalizer.normalize(
                                    docxResumeParser.extractDocText(content)),
                            false);
            case OTHER ->
                    throw new ResumeParsingException("Unsupported resume file type for parsing");
        };
    }

    private ParsedResumeText parsePdf(byte[] content, String fileName) {
        if (pdfResumeParser.isLikelyScanned(content)) {
            return parseScannedPdf(content, fileName);
        }
        String text = ResumeTextNormalizer.normalize(pdfResumeParser.extractText(content));
        if (text.isBlank()) {
            return parseScannedPdf(content, fileName);
        }
        return new ParsedResumeText(text, false);
    }

    private ParsedResumeText parseScannedPdf(byte[] content, String fileName) {
        if (!ocrService.isAvailable()) {
            throw new ResumeParsingException(
                    "Scanned/image-based PDF detected; OCR service is not available");
        }
        String ocrText =
                ocrService
                        .extractText(content, "application/pdf", fileName)
                        .map(ResumeTextNormalizer::normalize)
                        .filter(text -> !text.isBlank())
                        .orElseThrow(
                                () ->
                                        new ResumeParsingException(
                                                "OCR processing failed to extract text from scanned PDF"));
        return new ParsedResumeText(ocrText, true);
    }
}
