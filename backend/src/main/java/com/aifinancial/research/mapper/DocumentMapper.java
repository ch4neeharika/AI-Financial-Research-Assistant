package com.aifinancial.research.mapper;

import com.aifinancial.research.domain.document.Document;
import com.aifinancial.research.domain.document.DocumentPage;
import com.aifinancial.research.dto.document.DocumentPageResponse;
import com.aifinancial.research.dto.document.DocumentResponse;

public interface DocumentMapper {

    DocumentResponse toResponse(Document document);

    DocumentPageResponse toPageResponse(DocumentPage page);
}
