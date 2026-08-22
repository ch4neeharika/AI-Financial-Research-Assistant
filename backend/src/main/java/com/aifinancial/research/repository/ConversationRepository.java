package com.aifinancial.research.repository;

import com.aifinancial.research.domain.query.Conversation;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    Page<Conversation> findByOwnerId(UUID ownerId, Pageable pageable);

    Optional<Conversation> findByIdAndOwner_Id(UUID id, UUID ownerId);
}
