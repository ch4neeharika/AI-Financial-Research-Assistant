package com.aifinancial.research.client.extractive;

import com.aifinancial.research.client.AiResearchClient;
import org.springframework.stereotype.Component;

@Component
public class ExtractiveAiResearchClient implements AiResearchClient {

    public static final String MODEL_NAME = "extractive-retriever";

    @Override
    public String answerQuestion(String question, String context) {
        if (context == null || context.isBlank()) {
            return "I could not find relevant passages in your indexed reports for that question.";
        }
        return "Based on the cited pages of your uploaded reports:\n\n" + context.trim();
    }
}
