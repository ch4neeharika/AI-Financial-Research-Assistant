package com.aifinancial.research.mapper;

import com.aifinancial.research.domain.query.Answer;
import com.aifinancial.research.domain.query.Citation;
import com.aifinancial.research.domain.query.Query;
import com.aifinancial.research.dto.query.AnswerResponse;
import com.aifinancial.research.dto.query.CitationResponse;
import com.aifinancial.research.dto.query.QueryResponse;

public interface QueryMapper {

    QueryResponse toResponse(Query query, Answer answer);

    AnswerResponse toAnswerResponse(Answer answer);

    CitationResponse toCitationResponse(Citation citation);
}
