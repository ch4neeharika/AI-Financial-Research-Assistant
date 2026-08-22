package com.aifinancial.research.domain.query;

import com.aifinancial.research.domain.document.DocumentPage;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "citations")
@Getter
@Setter
@NoArgsConstructor
public class Citation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "answer_id", nullable = false)
    private Answer answer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_page_id", nullable = false)
    private DocumentPage documentPage;

    @Column(columnDefinition = "TEXT")
    private String snippet;

    @Column(name = "relevance_score", precision = 5, scale = 4)
    private BigDecimal relevanceScore;
}
