package com.aifinancial.research.repository;

import com.aifinancial.research.domain.query.Query;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueryRepository extends JpaRepository<Query, UUID> {

    @EntityGraph(attributePaths = {"conversation", "document"})
    Optional<Query> findByIdAndConversation_Owner_Id(UUID id, UUID ownerId);
}
