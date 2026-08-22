package com.aifinancial.research.repository;

import com.aifinancial.research.domain.document.Document;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    Page<Document> findByOwnerId(UUID ownerId, Pageable pageable);

    Optional<Document> findByIdAndOwner_Id(UUID id, UUID ownerId);
}
