package com.aifinancial.research.document;

import com.aifinancial.research.exception.BusinessException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfTextExtractor {

    public List<ExtractedPage> extract(Path pdf) {
        try (PDDocument document = PDDocument.load(pdf.toFile())) {
            int pageCount = document.getNumberOfPages();
            if (pageCount <= 0) {
                throw new BusinessException("PDF has no pages");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            List<ExtractedPage> pages = new ArrayList<>(pageCount);
            for (int pageNumber = 1; pageNumber <= pageCount; pageNumber++) {
                stripper.setStartPage(pageNumber);
                stripper.setEndPage(pageNumber);
                String text = stripper.getText(document);
                pages.add(new ExtractedPage(pageNumber, text == null ? "" : text.trim()));
            }
            return pages;
        } catch (InvalidPasswordException ex) {
            throw new BusinessException("Password-protected PDFs are not supported");
        } catch (IOException ex) {
            throw new BusinessException("Unable to read PDF");
        }
    }
}
