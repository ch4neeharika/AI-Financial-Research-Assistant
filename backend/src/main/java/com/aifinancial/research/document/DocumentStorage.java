package com.aifinancial.research.document;

import com.aifinancial.research.config.AppProperties;
import com.aifinancial.research.exception.BusinessException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class DocumentStorage {

    private static final String STORED_FILENAME = "source.pdf";

    private final Path root;

    public DocumentStorage(AppProperties appProperties) {
        this.root = Path.of(appProperties.storage().documentsPath()).toAbsolutePath().normalize();
    }

    public Path save(UUID userId, UUID documentId, InputStream content) {
        Path destination = resolve(userId, documentId);
        try {
            Files.createDirectories(destination.getParent());
            Files.copy(content, destination);
            return destination;
        } catch (IOException ex) {
            throw new BusinessException("Unable to store uploaded PDF");
        }
    }

    public Path resolve(UUID userId, UUID documentId) {
        return root.resolve(userId.toString()).resolve(documentId.toString()).resolve(STORED_FILENAME);
    }
}
