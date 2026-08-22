package com.aifinancial.research.dto.query;

import java.math.BigDecimal;
import java.util.UUID;

public record CitationResponse(
        UUID id,
        UUID documentId,
        UUID documentPageId,
        int pageNumber,
        String snippet,
        BigDecimal relevanceScore
) {
}
