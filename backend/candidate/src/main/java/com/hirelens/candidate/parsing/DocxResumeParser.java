package com.hirelens.candidate.parsing;

import com.hirelens.candidate.parsing.exception.ResumeParsingException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

@Component
public class DocxResumeParser {

    public String extractDocxText(byte[] content) {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(content));
                XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            String extracted = extractor.getText();
            if (extracted == null || extracted.isBlank()) {
                throw new ResumeParsingException("DOCX resume contains no extractable text");
            }
            return extracted;
        } catch (ResumeParsingException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResumeParsingException("Invalid or corrupted DOCX resume", ex);
        } catch (Exception ex) {
            throw new ResumeParsingException("Failed to parse DOCX resume", ex);
        }
    }

    public String extractDocText(byte[] content) {
        try (HWPFDocument document = new HWPFDocument(new ByteArrayInputStream(content));
                WordExtractor extractor = new WordExtractor(document)) {
            String extracted = extractor.getText();
            if (extracted == null || extracted.isBlank()) {
                throw new ResumeParsingException("DOC resume contains no extractable text");
            }
            return extracted;
        } catch (ResumeParsingException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new ResumeParsingException("Invalid or corrupted DOC resume", ex);
        } catch (Exception ex) {
            throw new ResumeParsingException("Failed to parse DOC resume", ex);
        }
    }
}
