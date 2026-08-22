package com.aifinancial.research.dto.query;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record AskQuestionRequest(
        UUID conversationId,
        UUID documentId,
        @NotBlank @Size(max = 4000) String question
) {
}
