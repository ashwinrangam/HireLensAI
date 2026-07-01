package com.hirelens.candidate.parsing;

import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.parsing.exception.ResumeParsingException;
import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfResumeParser {

    private final ResumeStorageProperties properties;

    public PdfResumeParser(ResumeStorageProperties properties) {
        this.properties = properties;
    }

    public String extractText(byte[] content) {
        try (PDDocument document = Loader.loadPDF(content)) {
            if (document.isEncrypted()) {
                throw new ResumeParsingException("Encrypted PDF resumes are not supported");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            String extracted = stripper.getText(document);
            if (extracted == null || extracted.isBlank()) {
                throw new ResumeParsingException("PDF resume contains no extractable text");
            }
            return extracted;
        } catch (ResumeParsingException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResumeParsingException("Failed to read PDF resume", ex);
        } catch (Exception ex) {
            throw new ResumeParsingException("Unreadable or corrupted PDF resume", ex);
        }
    }

    public boolean isLikelyScanned(byte[] content) {
        try {
            String text = extractTextSafely(content);
            return text.length() < properties.getParsing().getMinExtractedPdfTextLength();
        } catch (ResumeParsingException ex) {
            return true;
        }
    }

    private String extractTextSafely(byte[] content) {
        try (PDDocument document = Loader.loadPDF(content)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String extracted = stripper.getText(document);
            return extracted == null ? "" : extracted.trim();
        } catch (Exception ex) {
            return "";
        }
    }
}
