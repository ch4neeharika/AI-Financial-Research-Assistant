package com.aifinancial.research.document;

import static org.assertj.core.api.Assertions.assertThat;

import com.aifinancial.research.support.TestPdfs;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PdfTextExtractorTest {

    private final PdfTextExtractor extractor = new PdfTextExtractor();

    @Test
    void extract_readsEachPage(@TempDir Path tempDir) throws Exception {
        Path pdf = tempDir.resolve("acme.pdf");
        Files.write(pdf, TestPdfs.acmeHighlights());

        List<ExtractedPage> pages = extractor.extract(pdf);

        assertThat(pages).hasSize(2);
        assertThat(pages.get(0).pageNumber()).isEqualTo(1);
        assertThat(pages.get(0).text()).contains("428.6 million");
        assertThat(pages.get(1).text()).contains("FY2025");
    }
}
