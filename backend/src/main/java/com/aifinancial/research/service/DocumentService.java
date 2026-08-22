package com.aifinancial.research.service;

import com.aifinancial.research.dto.common.PageResponse;
import com.aifinancial.research.dto.document.DocumentPageResponse;
import com.aifinancial.research.dto.document.DocumentResponse;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {

    PageResponse<DocumentResponse> list(UUID userId, Pageable pageable);

    DocumentResponse get(UUID userId, UUID documentId);

    DocumentResponse upload(UUID userId, MultipartFile file);

    DocumentPageResponse getPage(UUID userId, UUID documentId, int pageNumber);

    Resource loadFile(UUID userId, UUID documentId);
}
