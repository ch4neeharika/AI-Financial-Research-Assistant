package com.aifinancial.research.repository;

import com.aifinancial.research.domain.query.Citation;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CitationRepository extends JpaRepository<Citation, UUID> {

    List<Citation> findByAnswerId(UUID answerId);
}
