package com.aifinancial.research.dto.document;

import java.util.UUID;

public record DocumentPageResponse(
        UUID id,
        UUID documentId,
        int pageNumber,
        String extractedText
) {
}
