package com.aifinancial.research.repository;

import com.aifinancial.research.domain.document.DocumentPage;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentPageRepository extends JpaRepository<DocumentPage, UUID> {

    List<DocumentPage> findByDocumentIdOrderByPageNumberAsc(UUID documentId);

    Optional<DocumentPage> findByDocumentIdAndPageNumber(UUID documentId, int pageNumber);
}
