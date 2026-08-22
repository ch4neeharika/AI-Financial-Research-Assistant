package com.aifinancial.research.mapper;

import com.aifinancial.research.domain.query.Answer;
import com.aifinancial.research.domain.query.Citation;
import com.aifinancial.research.domain.query.Query;
import com.aifinancial.research.dto.query.AnswerResponse;
import com.aifinancial.research.dto.query.CitationResponse;
import com.aifinancial.research.dto.query.QueryResponse;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class QueryMapperImpl implements QueryMapper {

    @Override
    public QueryResponse toResponse(Query query, Answer answer, List<Citation> citations) {
        return new QueryResponse(
                query.getId(),
                query.getConversation().getId(),
                query.getDocument() == null ? null : query.getDocument().getId(),
                query.getQuestion(),
                query.getCreatedAt(),
                answer == null ? null : toAnswerResponse(answer, citations)
        );
    }

    @Override
    public AnswerResponse toAnswerResponse(Answer answer, List<Citation> citations) {
        return new AnswerResponse(
                answer.getId(),
                answer.getContent(),
                answer.getModelName(),
                answer.getCreatedAt(),
                citations.stream().map(this::toCitationResponse).toList()
        );
    }

    @Override
    public CitationResponse toCitationResponse(Citation citation) {
        return new CitationResponse(
                citation.getId(),
                citation.getDocumentPage().getDocument().getId(),
                citation.getDocumentPage().getId(),
                citation.getDocumentPage().getPageNumber(),
                citation.getSnippet(),
                citation.getRelevanceScore()
        );
    }
}
