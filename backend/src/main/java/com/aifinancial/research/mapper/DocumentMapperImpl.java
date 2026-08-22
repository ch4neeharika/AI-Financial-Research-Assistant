package com.aifinancial.research.mapper;

import com.aifinancial.research.domain.document.Document;
import com.aifinancial.research.domain.document.DocumentPage;
import com.aifinancial.research.dto.document.DocumentPageResponse;
import com.aifinancial.research.dto.document.DocumentResponse;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapperImpl implements DocumentMapper {

    @Override
    public DocumentResponse toResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getOriginalFilename(),
                document.getContentType(),
                document.getFileSizeBytes(),
                document.getPageCount(),
                document.getStatus(),
                document.getCreatedAt()
        );
    }

    @Override
    public DocumentPageResponse toPageResponse(DocumentPage page) {
        return new DocumentPageResponse(
                page.getId(),
                page.getDocument().getId(),
                page.getPageNumber(),
                page.getExtractedText()
        );
    }
}
