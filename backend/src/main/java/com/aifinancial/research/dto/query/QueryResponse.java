package com.aifinancial.research.dto.query;

import java.time.Instant;
import java.util.UUID;

public record QueryResponse(
        UUID id,
        UUID conversationId,
        UUID documentId,
        String question,
        Instant createdAt,
        AnswerResponse answer
) {
}
