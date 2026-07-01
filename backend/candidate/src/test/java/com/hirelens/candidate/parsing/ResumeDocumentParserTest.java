package com.hirelens.candidate.parsing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hirelens.candidate.config.ResumeStorageProperties;
import com.hirelens.candidate.entity.ResumeFileType;
import com.hirelens.candidate.parsing.exception.ResumeParsingException;
import com.hirelens.candidate.parsing.ocr.PlaceholderOcrService;
import org.junit.jupiter.api.Test;

class ResumeDocumentParserTest {

    @Test
    void parsesPdfDocxAndRoutesScannedPdfToOcrPlaceholder() throws Exception {
        ResumeStorageProperties properties = new ResumeStorageProperties();
        properties.getParsing().getOcr().setPlaceholderEnabled(true);

        ResumeDocumentParser parser =
                new ResumeDocumentParser(
                        new PdfResumeParser(properties),
                        new DocxResumeParser(),
                        new PlaceholderOcrService(properties));

        var pdfResult =
                parser.parse(SampleResumeFiles.textBasedPdf(), ResumeFileType.PDF, "alex.pdf");
        assertThat(pdfResult.text()).contains("Alex Rivera");
        assertThat(pdfResult.ocrUsed()).isFalse();

        var docxResult =
                parser.parse(SampleResumeFiles.textBasedDocx(), ResumeFileType.DOCX, "alex.docx");
        assertThat(docxResult.text()).contains("Alex Rivera");

        var scannedResult =
                parser.parse(SampleResumeFiles.blankPdf(), ResumeFileType.PDF, "scan.pdf");
        assertThat(scannedResult.ocrUsed()).isTrue();
        assertThat(scannedResult.text()).contains("OCR placeholder");
    }

    @Test
    void failsScannedPdfWhenOcrUnavailable() throws Exception {
        ResumeStorageProperties properties = new ResumeStorageProperties();
        properties.getParsing().getOcr().setPlaceholderEnabled(false);

        ResumeDocumentParser parser =
                new ResumeDocumentParser(
                        new PdfResumeParser(properties),
                        new DocxResumeParser(),
                        new PlaceholderOcrService(properties));

        assertThatThrownBy(
                        () ->
                                parser.parse(
                                        SampleResumeFiles.blankPdf(),
                                        ResumeFileType.PDF,
                                        "scan.pdf"))
                .isInstanceOf(ResumeParsingException.class)
                .hasMessageContaining("OCR service is not available");
    }
}
