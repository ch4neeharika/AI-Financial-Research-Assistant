package com.aifinancial.research.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.aifinancial.research.client.extractive.ExtractiveAiResearchClient;
import com.aifinancial.research.domain.document.Document;
import com.aifinancial.research.domain.document.DocumentPage;
import com.aifinancial.research.domain.document.DocumentStatus;
import com.aifinancial.research.domain.query.Answer;
import com.aifinancial.research.domain.query.Citation;
import com.aifinancial.research.domain.query.Conversation;
import com.aifinancial.research.domain.query.Query;
import com.aifinancial.research.domain.user.Role;
import com.aifinancial.research.domain.user.User;
import com.aifinancial.research.dto.query.AskQuestionRequest;
import com.aifinancial.research.dto.query.QueryResponse;
import com.aifinancial.research.exception.BusinessException;
import com.aifinancial.research.mapper.QueryMapperImpl;
import com.aifinancial.research.repository.AnswerRepository;
import com.aifinancial.research.repository.CitationRepository;
import com.aifinancial.research.repository.ConversationRepository;
import com.aifinancial.research.repository.DocumentPageRepository;
import com.aifinancial.research.repository.DocumentRepository;
import com.aifinancial.research.repository.QueryRepository;
import com.aifinancial.research.repository.UserRepository;
import com.aifinancial.research.service.impl.QueryServiceImpl;
import com.aifinancial.research.service.retrieval.KeywordPageRetriever;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QueryServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DocumentPageRepository documentPageRepository;

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private QueryRepository queryRepository;

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private CitationRepository citationRepository;

    private QueryService queryService;
    private UUID userId;
    private Document document;
    private DocumentPage revenuePage;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        document = new Document();
        document.setId(UUID.randomUUID());
        document.setOriginalFilename("Acme-FY2024-Highlights.pdf");
        document.setStatus(DocumentStatus.INDEXED);

        revenuePage = new DocumentPage();
        revenuePage.setId(UUID.randomUUID());
        revenuePage.setDocument(document);
        revenuePage.setPageNumber(1);
        revenuePage.setExtractedText("Revenue was 428.6 million, up 11 percent year over year.");

        queryService = new QueryServiceImpl(
                userRepository,
                documentRepository,
                documentPageRepository,
                conversationRepository,
                queryRepository,
                answerRepository,
                citationRepository,
                new KeywordPageRetriever(),
                new ExtractiveAiResearchClient(),
                new QueryMapperImpl()
        );
    }

    @Test
    void ask_returnsCitedAnswerFromIndexedPages() {
        User owner = user(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(owner));
        when(documentPageRepository.findByDocument_Owner_IdAndDocument_StatusOrderByPageNumberAsc(
                userId,
                DocumentStatus.INDEXED
        )).thenReturn(List.of(revenuePage));
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(invocation -> {
            Conversation conversation = invocation.getArgument(0);
            conversation.setId(UUID.randomUUID());
            return conversation;
        });
        when(queryRepository.save(any(Query.class))).thenAnswer(invocation -> {
            Query query = invocation.getArgument(0);
            query.setId(UUID.randomUUID());
            query.setCreatedAt(Instant.now());
            return query;
        });
        when(answerRepository.save(any(Answer.class))).thenAnswer(invocation -> {
            Answer answer = invocation.getArgument(0);
            answer.setId(UUID.randomUUID());
            answer.setCreatedAt(Instant.now());
            return answer;
        });
        when(citationRepository.save(any(Citation.class))).thenAnswer(invocation -> {
            Citation citation = invocation.getArgument(0);
            citation.setId(UUID.randomUUID());
            return citation;
        });

        QueryResponse response = queryService.ask(
                userId,
                new AskQuestionRequest(null, null, "What was revenue growth?")
        );

        assertThat(response.answer()).isNotNull();
        assertThat(response.answer().content()).contains("428.6 million");
        assertThat(response.answer().citations()).hasSize(1);
        assertThat(response.answer().citations().get(0).pageNumber()).isEqualTo(1);
        assertThat(response.answer().citations().get(0).documentId()).isEqualTo(document.getId());
    }

    @Test
    void ask_requiresIndexedDocuments() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user(userId)));
        when(documentPageRepository.findByDocument_Owner_IdAndDocument_StatusOrderByPageNumberAsc(
                userId,
                DocumentStatus.INDEXED
        )).thenReturn(List.of());

        assertThatThrownBy(() -> queryService.ask(
                userId,
                new AskQuestionRequest(null, null, "What was revenue?")
        )).isInstanceOf(BusinessException.class);
    }

    private static User user(UUID id) {
        User user = new User();
        user.setId(id);
        user.setEmail("neeharika@example.com");
        user.setPasswordHash("hash");
        user.setFullName("Neeharika");
        user.setRole(Role.USER);
        return user;
    }
}
