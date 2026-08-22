package com.aifinancial.research.repository;

import com.aifinancial.research.domain.query.Citation;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitationRepository extends JpaRepository<Citation, UUID> {

    @EntityGraph(attributePaths = {"documentPage", "documentPage.document"})
    List<Citation> findByAnswerId(UUID answerId);
}
