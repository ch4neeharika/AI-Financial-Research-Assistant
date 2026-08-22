package com.aifinancial.research.repository;

import com.aifinancial.research.domain.query.Answer;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerRepository extends JpaRepository<Answer, UUID> {

    Optional<Answer> findByQueryId(UUID queryId);
}
