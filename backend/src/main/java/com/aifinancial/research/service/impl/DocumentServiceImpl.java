package com.aifinancial.research.service.impl;

import com.aifinancial.research.dto.common.PageResponse;
import com.aifinancial.research.dto.document.DocumentPageResponse;
import com.aifinancial.research.dto.document.DocumentResponse;
import com.aifinancial.research.service.DocumentService;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentServiceImpl implements DocumentService {

    @Override
    public PageResponse<DocumentResponse> list(UUID userId, Pageable pageable) {
        throw new UnsupportedOperationException("Document listing is not implemented");
    }

    @Override
    public DocumentResponse get(UUID userId, UUID documentId) {
        throw new UnsupportedOperationException("Document retrieval is not implemented");
    }

    @Override
    public DocumentResponse upload(UUID userId, MultipartFile file) {
        throw new UnsupportedOperationException("PDF upload is not implemented");
    }

    @Override
    public DocumentPageResponse getPage(UUID userId, UUID documentId, int pageNumber) {
        throw new UnsupportedOperationException("Cited page retrieval is not implemented");
    }
}
