package com.aifinancial.research.service.retrieval;

import com.aifinancial.research.domain.document.DocumentPage;

public record ScoredPassage(DocumentPage page, double score, String snippet) {
}
