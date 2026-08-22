package com.aifinancial.research.controller;

import com.aifinancial.research.dto.common.PageResponse;
import com.aifinancial.research.dto.document.DocumentPageResponse;
import com.aifinancial.research.dto.document.DocumentResponse;
import com.aifinancial.research.security.SecurityUtils;
import com.aifinancial.research.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Documents")
public class DocumentController {

    private final DocumentService documentService;

    @GetMapping
    @Operation(summary = "List uploaded financial reports")
    public PageResponse<DocumentResponse> list(@PageableDefault(size = 20) Pageable pageable) {
        return documentService.list(currentUserId(), pageable);
    }

    @GetMapping("/{documentId}")
    @Operation(summary = "Get document metadata")
    public DocumentResponse get(@PathVariable UUID documentId) {
        return documentService.get(currentUserId(), documentId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload a financial PDF")
    public DocumentResponse upload(@RequestPart("file") MultipartFile file) {
        return documentService.upload(currentUserId(), file);
    }

    @GetMapping("/{documentId}/file")
    @Operation(summary = "Download the stored PDF")
    public ResponseEntity<Resource> file(@PathVariable UUID documentId) {
        UUID userId = currentUserId();
        DocumentResponse document = documentService.get(userId, documentId);
        Resource file = documentService.loadFile(userId, documentId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.originalFilename() + "\"")
                .body(file);
    }

    @GetMapping("/{documentId}/pages/{pageNumber}")
    @Operation(summary = "Get a cited document page")
    public DocumentPageResponse getPage(
            @PathVariable UUID documentId,
            @PathVariable int pageNumber
    ) {
        return documentService.getPage(currentUserId(), documentId, pageNumber);
    }

    private UUID currentUserId() {
        return SecurityUtils.requireCurrentUserId();
    }
}
