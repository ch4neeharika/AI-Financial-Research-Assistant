package com.aifinancial.research.repository;

import com.aifinancial.research.domain.query.Query;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QueryRepository extends JpaRepository<Query, UUID> {
}
