package com.aifinancial.research.dto.query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AnswerResponse(
        UUID id,
        String content,
        String modelName,
        Instant createdAt,
        List<CitationResponse> citations
) {
}
