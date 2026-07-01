package com.hirelens.candidate.parsing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hirelens.candidate.parsing.exception.ResumeParsingException;
import org.junit.jupiter.api.Test;

class DocxResumeParserTest {

    private final DocxResumeParser parser = new DocxResumeParser();

    @Test
    void extractsAndNormalizesDocxText() throws Exception {
        String text = parser.extractDocxText(SampleResumeFiles.textBasedDocx());

        assertThat(text).contains("Alex Rivera");
    }

    @Test
    void handlesCorruptedDocxGracefully() {
        assertThatThrownBy(() -> parser.extractDocxText("broken-docx".getBytes()))
                .isInstanceOf(ResumeParsingException.class)
                .hasMessageContaining("DOCX");
    }
}
