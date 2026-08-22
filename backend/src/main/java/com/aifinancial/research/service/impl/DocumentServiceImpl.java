package com.aifinancial.research.service.impl;

import com.aifinancial.research.document.DocumentStorage;
import com.aifinancial.research.document.ExtractedPage;
import com.aifinancial.research.document.PdfTextExtractor;
import com.aifinancial.research.domain.document.Document;
import com.aifinancial.research.domain.document.DocumentPage;
import com.aifinancial.research.domain.document.DocumentStatus;
import com.aifinancial.research.domain.user.User;
import com.aifinancial.research.dto.common.PageResponse;
import com.aifinancial.research.dto.document.DocumentPageResponse;
import com.aifinancial.research.dto.document.DocumentResponse;
import com.aifinancial.research.exception.BusinessException;
import com.aifinancial.research.exception.ResourceNotFoundException;
import com.aifinancial.research.mapper.DocumentMapper;
import com.aifinancial.research.repository.DocumentPageRepository;
import com.aifinancial.research.repository.DocumentRepository;
import com.aifinancial.research.repository.UserRepository;
import com.aifinancial.research.service.DocumentService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private static final byte[] PDF_MAGIC = new byte[] {'%', 'P', 'D', 'F'};

    private final DocumentRepository documentRepository;
    private final DocumentPageRepository documentPageRepository;
    private final UserRepository userRepository;
    private final DocumentMapper documentMapper;
    private final DocumentStorage documentStorage;
    private final PdfTextExtractor pdfTextExtractor;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DocumentResponse> list(UUID userId, Pageable pageable) {
        Page<DocumentResponse> page = documentRepository.findByOwnerId(userId, pageable)
                .map(documentMapper::toResponse);
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse get(UUID userId, UUID documentId) {
        return documentMapper.toResponse(requireDocument(userId, documentId));
    }

    @Override
    @Transactional
    public DocumentResponse upload(UUID userId, MultipartFile file) {
        validatePdf(file);
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Document document = new Document();
        document.setOwner(owner);
        document.setOriginalFilename(safeFilename(file.getOriginalFilename()));
        document.setContentType(MediaType.APPLICATION_PDF_VALUE);
        document.setFileSizeBytes(file.getSize());
        document.setStatus(DocumentStatus.PROCESSING);
        document.setStoragePath("pending");
        document = documentRepository.saveAndFlush(document);

        Path stored;
        try {
            stored = documentStorage.save(userId, document.getId(), file.getInputStream());
        } catch (IOException ex) {
            document.setStatus(DocumentStatus.FAILED);
            throw new BusinessException("Unable to read uploaded file");
        }
        document.setStoragePath(stored.toString());

        try {
            List<ExtractedPage> pages = pdfTextExtractor.extract(stored);
            for (ExtractedPage extracted : pages) {
                DocumentPage page = new DocumentPage();
                page.setDocument(document);
                page.setPageNumber(extracted.pageNumber());
                page.setExtractedText(extracted.text());
                documentPageRepository.save(page);
            }
            document.setPageCount(pages.size());
            document.setStatus(DocumentStatus.INDEXED);
            log.info("Indexed documentId={} pages={}", document.getId(), pages.size());
        } catch (RuntimeException ex) {
            document.setStatus(DocumentStatus.FAILED);
            log.warn("Failed to index documentId={}", document.getId(), ex);
        }

        return documentMapper.toResponse(document);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentPageResponse getPage(UUID userId, UUID documentId, int pageNumber) {
        Document document = requireDocument(userId, documentId);
        DocumentPage page = documentPageRepository.findByDocumentIdAndPageNumber(document.getId(), pageNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Document page not found"));
        return documentMapper.toPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource loadFile(UUID userId, UUID documentId) {
        Document document = requireDocument(userId, documentId);
        Path path = Path.of(document.getStoragePath());
        if (!Files.isRegularFile(path)) {
            path = documentStorage.resolve(userId, documentId);
        }
        if (!Files.isRegularFile(path)) {
            throw new ResourceNotFoundException("Stored PDF was not found");
        }
        return new FileSystemResource(path);
    }

    private Document requireDocument(UUID userId, UUID documentId) {
        return documentRepository.findByIdAndOwner_Id(documentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    private static void validatePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("A PDF file is required");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String contentType = file.getContentType() == null ? "" : file.getContentType();
        boolean pdfName = filename.toLowerCase(Locale.ROOT).endsWith(".pdf");
        boolean pdfType = MediaType.APPLICATION_PDF_VALUE.equalsIgnoreCase(contentType)
                || "application/x-pdf".equalsIgnoreCase(contentType);
        if (!pdfName && !pdfType) {
            throw new BusinessException("Only PDF files are supported");
        }
        try {
            byte[] header = file.getBytes();
            if (header.length < PDF_MAGIC.length) {
                throw new BusinessException("Only PDF files are supported");
            }
            for (int i = 0; i < PDF_MAGIC.length; i++) {
                if (header[i] != PDF_MAGIC[i]) {
                    throw new BusinessException("Only PDF files are supported");
                }
            }
        } catch (IOException ex) {
            throw new BusinessException("Unable to read uploaded file");
        }
    }

    private static String safeFilename(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "report.pdf";
        }
        String name = Path.of(originalFilename).getFileName().toString();
        return name.isBlank() ? "report.pdf" : name;
    }
}
