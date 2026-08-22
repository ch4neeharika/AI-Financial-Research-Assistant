package com.aifinancial.research.service.impl;

import com.aifinancial.research.dto.query.AskQuestionRequest;
import com.aifinancial.research.dto.query.QueryResponse;
import com.aifinancial.research.service.QueryService;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class QueryServiceImpl implements QueryService {

    @Override
    public QueryResponse ask(UUID userId, AskQuestionRequest request) {
        throw new UnsupportedOperationException("Question answering is not implemented");
    }

    @Override
    public QueryResponse get(UUID userId, UUID queryId) {
        throw new UnsupportedOperationException("Query retrieval is not implemented");
    }
}
