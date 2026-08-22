package com.aifinancial.research.mapper;

import com.aifinancial.research.domain.query.Answer;
import com.aifinancial.research.domain.query.Citation;
import com.aifinancial.research.domain.query.Query;
import com.aifinancial.research.dto.query.AnswerResponse;
import com.aifinancial.research.dto.query.CitationResponse;
import com.aifinancial.research.dto.query.QueryResponse;
import java.util.List;

public interface QueryMapper {

    QueryResponse toResponse(Query query, Answer answer, List<Citation> citations);

    AnswerResponse toAnswerResponse(Answer answer, List<Citation> citations);

    CitationResponse toCitationResponse(Citation citation);
}
