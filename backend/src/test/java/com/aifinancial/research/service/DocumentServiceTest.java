package com.aifinancial.research.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.aifinancial.research.config.AppProperties;
import com.aifinancial.research.document.DocumentStorage;
import com.aifinancial.research.document.PdfTextExtractor;
import com.aifinancial.research.domain.document.Document;
import com.aifinancial.research.domain.document.DocumentPage;
import com.aifinancial.research.domain.document.DocumentStatus;
import com.aifinancial.research.domain.user.Role;
import com.aifinancial.research.domain.user.User;
import com.aifinancial.research.dto.document.DocumentResponse;
import com.aifinancial.research.exception.BusinessException;
import com.aifinancial.research.mapper.DocumentMapperImpl;
import com.aifinancial.research.repository.DocumentPageRepository;
import com.aifinancial.research.repository.DocumentRepository;
import com.aifinancial.research.repository.UserRepository;
import com.aifinancial.research.service.impl.DocumentServiceImpl;
import com.aifinancial.research.support.TestPdfs;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DocumentPageRepository documentPageRepository;

    @Mock
    private UserRepository userRepository;

    @TempDir
    Path tempDir;

    private DocumentService documentService;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        AppProperties properties = new AppProperties(
                new AppProperties.Security("test-secret-key-which-is-at-least-256-bits-long", 3600),
                new AppProperties.Storage(tempDir.toString()),
                new AppProperties.Cors("http://localhost:5173"),
                new AppProperties.Market("http://localhost", "http://localhost", "test", 1000, 1000)
        );
        documentService = new DocumentServiceImpl(
                documentRepository,
                documentPageRepository,
                userRepository,
                new DocumentMapperImpl(),
                new DocumentStorage(properties),
                new PdfTextExtractor()
        );
    }

    @Test
    void upload_indexesPdfPages() throws Exception {
        User owner = user(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(owner));
        when(documentRepository.saveAndFlush(any(Document.class))).thenAnswer(invocation -> {
            Document document = invocation.getArgument(0);
            document.setId(UUID.randomUUID());
            return document;
        });
        when(documentPageRepository.save(any(DocumentPage.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "Acme-FY2024-Highlights.pdf",
                "application/pdf",
                TestPdfs.acmeHighlights()
        );

        DocumentResponse response = documentService.upload(userId, file);

        assertThat(response.status()).isEqualTo(DocumentStatus.INDEXED);
        assertThat(response.pageCount()).isEqualTo(2);
        assertThat(response.originalFilename()).isEqualTo("Acme-FY2024-Highlights.pdf");
    }

    @Test
    void upload_rejectsNonPdf() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "notes.txt",
                "text/plain",
                "not a pdf".getBytes()
        );

        assertThatThrownBy(() -> documentService.upload(userId, file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("PDF");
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
