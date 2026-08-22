package com.aifinancial.research.repository;

import com.aifinancial.research.domain.document.DocumentPage;
import com.aifinancial.research.domain.document.DocumentStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentPageRepository extends JpaRepository<DocumentPage, UUID> {

    @EntityGraph(attributePaths = "document")
    List<DocumentPage> findByDocumentIdOrderByPageNumberAsc(UUID documentId);

    Optional<DocumentPage> findByDocumentIdAndPageNumber(UUID documentId, int pageNumber);

    @EntityGraph(attributePaths = "document")
    List<DocumentPage> findByDocument_Owner_IdAndDocument_StatusOrderByPageNumberAsc(
            UUID ownerId,
            DocumentStatus status
    );
}
