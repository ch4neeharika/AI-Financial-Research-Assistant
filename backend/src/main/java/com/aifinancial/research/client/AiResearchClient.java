package com.aifinancial.research.client;

/**
 * Outbound contract for the future LLM / retrieval provider.
 * Implementation is intentionally omitted.
 */
public interface AiResearchClient {

    String answerQuestion(String question, String context);
}
