package com.aifinancial.research.service;

import com.aifinancial.research.dto.query.AskQuestionRequest;
import com.aifinancial.research.dto.query.QueryResponse;
import java.util.UUID;

public interface QueryService {

    QueryResponse ask(UUID userId, AskQuestionRequest request);

    QueryResponse get(UUID userId, UUID queryId);
}
