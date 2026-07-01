package com.hirelens.candidate.parsing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hirelens.candidate.parsing.exception.ResumeParsingException;
import org.junit.jupiter.api.Test;

class PdfResumeParserTest {

    private final PdfResumeParser parser = new PdfResumeParser(defaultProperties());

    @Test
    void extractsTextFromTextBasedPdf() throws Exception {
        String text = parser.extractText(SampleResumeFiles.textBasedPdf());

        assertThat(text).contains("Alex Rivera");
        assertThat(text).contains("Backend Engineer");
    }

    @Test
    void rejectsUnreadablePdfPayload() {
        assertThatThrownBy(() -> parser.extractText("not-a-pdf".getBytes()))
                .isInstanceOf(ResumeParsingException.class)
                .hasMessageContaining("PDF");
    }

    @Test
    void detectsLikelyScannedPdfWhenTextIsMinimal() throws Exception {
        assertThat(parser.isLikelyScanned(SampleResumeFiles.blankPdf())).isTrue();
    }

    private static com.hirelens.candidate.config.ResumeStorageProperties defaultProperties() {
        com.hirelens.candidate.config.ResumeStorageProperties properties =
                new com.hirelens.candidate.config.ResumeStorageProperties();
        properties.getParsing().setMinExtractedPdfTextLength(32);
        return properties;
    }
}
