package com.aifinancial.research.service.retrieval;

import static org.assertj.core.api.Assertions.assertThat;

import com.aifinancial.research.domain.document.Document;
import com.aifinancial.research.domain.document.DocumentPage;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class KeywordPageRetrieverTest {

    private final KeywordPageRetriever retriever = new KeywordPageRetriever();

    @Test
    void rank_prefersPagesMatchingTheQuestion() {
        Document document = new Document();
        document.setId(UUID.randomUUID());
        document.setOriginalFilename("Acme.pdf");

        DocumentPage revenue = page(document, 1, "Revenue was 428.6 million, up 11 percent year over year.");
        DocumentPage outlook = page(document, 2, "Outlook. Hiring will remain measured in FY2025.");

        List<ScoredPassage> ranked = retriever.rank("What was revenue growth?", List.of(outlook, revenue), 2);

        assertThat(ranked.get(0).page().getPageNumber()).isEqualTo(1);
        assertThat(ranked.get(0).score()).isGreaterThan(ranked.get(1).score());
        assertThat(ranked.get(0).snippet()).contains("428.6 million");
    }

    private static DocumentPage page(Document document, int number, String text) {
        DocumentPage page = new DocumentPage();
        page.setId(UUID.randomUUID());
        page.setDocument(document);
        page.setPageNumber(number);
        page.setExtractedText(text);
        return page;
    }
}
