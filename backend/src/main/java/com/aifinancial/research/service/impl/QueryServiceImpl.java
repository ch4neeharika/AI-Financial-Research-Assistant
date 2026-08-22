package com.aifinancial.research.service.impl;

import com.aifinancial.research.client.AiResearchClient;
import com.aifinancial.research.client.extractive.ExtractiveAiResearchClient;
import com.aifinancial.research.domain.document.Document;
import com.aifinancial.research.domain.document.DocumentPage;
import com.aifinancial.research.domain.document.DocumentStatus;
import com.aifinancial.research.domain.query.Answer;
import com.aifinancial.research.domain.query.Citation;
import com.aifinancial.research.domain.query.Conversation;
import com.aifinancial.research.domain.query.Query;
import com.aifinancial.research.domain.user.User;
import com.aifinancial.research.dto.query.AskQuestionRequest;
import com.aifinancial.research.dto.query.QueryResponse;
import com.aifinancial.research.exception.BusinessException;
import com.aifinancial.research.exception.ResourceNotFoundException;
import com.aifinancial.research.mapper.QueryMapper;
import com.aifinancial.research.repository.AnswerRepository;
import com.aifinancial.research.repository.CitationRepository;
import com.aifinancial.research.repository.ConversationRepository;
import com.aifinancial.research.repository.DocumentPageRepository;
import com.aifinancial.research.repository.DocumentRepository;
import com.aifinancial.research.repository.QueryRepository;
import com.aifinancial.research.repository.UserRepository;
import com.aifinancial.research.service.QueryService;
import com.aifinancial.research.service.retrieval.KeywordPageRetriever;
import com.aifinancial.research.service.retrieval.ScoredPassage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class QueryServiceImpl implements QueryService {

    private static final int MAX_PASSAGES = 3;

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;
    private final DocumentPageRepository documentPageRepository;
    private final ConversationRepository conversationRepository;
    private final QueryRepository queryRepository;
    private final AnswerRepository answerRepository;
    private final CitationRepository citationRepository;
    private final KeywordPageRetriever keywordPageRetriever;
    private final AiResearchClient aiResearchClient;
    private final QueryMapper queryMapper;

    @Override
    @Transactional
    public QueryResponse ask(UUID userId, AskQuestionRequest request) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Document scopedDocument = request.documentId() == null ? null : requireIndexedDocument(userId, request.documentId());
        List<DocumentPage> pages = loadPages(userId, scopedDocument);
        if (pages.isEmpty()) {
            throw new BusinessException("Upload a PDF and wait until it is indexed before asking a question");
        }

        List<ScoredPassage> passages = keywordPageRetriever.rank(request.question(), pages, MAX_PASSAGES);
        String context = buildContext(passages);
        String answerText = aiResearchClient.answerQuestion(request.question(), context);

        Conversation conversation = resolveConversation(owner, request.conversationId(), request.question());
        Query query = new Query();
        query.setConversation(conversation);
        query.setDocument(scopedDocument);
        query.setQuestion(request.question().trim());
        query = queryRepository.save(query);

        Answer answer = new Answer();
        answer.setQuery(query);
        answer.setContent(answerText);
        answer.setModelName(ExtractiveAiResearchClient.MODEL_NAME);
        answer = answerRepository.save(answer);

        List<Citation> citations = new ArrayList<>();
        for (ScoredPassage passage : passages) {
            if (passage.snippet() == null || passage.snippet().isBlank()) {
                continue;
            }
            Citation citation = new Citation();
            citation.setAnswer(answer);
            citation.setDocumentPage(passage.page());
            citation.setSnippet(passage.snippet());
            citation.setRelevanceScore(BigDecimal.valueOf(passage.score()).setScale(4, RoundingMode.HALF_UP));
            citations.add(citationRepository.save(citation));
        }

        log.info("Answered queryId={} citations={}", query.getId(), citations.size());
        return queryMapper.toResponse(query, answer, citations);
    }

    @Override
    @Transactional(readOnly = true)
    public QueryResponse get(UUID userId, UUID queryId) {
        Query query = queryRepository.findByIdAndConversation_Owner_Id(queryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Query not found"));
        Answer answer = answerRepository.findByQueryId(query.getId()).orElse(null);
        List<Citation> citations = answer == null ? List.of() : citationRepository.findByAnswerId(answer.getId());
        return queryMapper.toResponse(query, answer, citations);
    }

    private Conversation resolveConversation(User owner, UUID conversationId, String question) {
        if (conversationId != null) {
            return conversationRepository.findByIdAndOwner_Id(conversationId, owner.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
        }
        Conversation conversation = new Conversation();
        conversation.setOwner(owner);
        conversation.setTitle(titleFrom(question));
        return conversationRepository.save(conversation);
    }

    private Document requireIndexedDocument(UUID userId, UUID documentId) {
        Document document = documentRepository.findByIdAndOwner_Id(documentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        if (document.getStatus() != DocumentStatus.INDEXED) {
            throw new BusinessException("That report is not indexed yet");
        }
        return document;
    }

    private List<DocumentPage> loadPages(UUID userId, Document scopedDocument) {
        if (scopedDocument != null) {
            return documentPageRepository.findByDocumentIdOrderByPageNumberAsc(scopedDocument.getId());
        }
        return documentPageRepository.findByDocument_Owner_IdAndDocument_StatusOrderByPageNumberAsc(
                userId,
                DocumentStatus.INDEXED
        );
    }

    private static String buildContext(List<ScoredPassage> passages) {
        StringBuilder context = new StringBuilder();
        for (ScoredPassage passage : passages) {
            if (passage.snippet() == null || passage.snippet().isBlank()) {
                continue;
            }
            String filename = passage.page().getDocument().getOriginalFilename();
            context.append(filename)
                    .append(" · page ")
                    .append(passage.page().getPageNumber())
                    .append(": ")
                    .append(passage.snippet())
                    .append("\n\n");
        }
        return context.toString().trim();
    }

    private static String titleFrom(String question) {
        String trimmed = question.trim();
        if (trimmed.length() <= 80) {
            return trimmed;
        }
        return trimmed.substring(0, 80).trim() + "...";
    }
}
