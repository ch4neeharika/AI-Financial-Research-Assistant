package com.aifinancial.research.dto.document;

import com.aifinancial.research.domain.document.DocumentStatus;
import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String originalFilename,
        String contentType,
        long fileSizeBytes,
        Integer pageCount,
        DocumentStatus status,
        Instant createdAt
) {
}
