package com.prisme.documents.infrastructure;

import com.prisme.documents.application.TextExtractor;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

/**
 * Extracts the text layer of PDF documents with Apache PDFBox. Scanned PDFs without text layer yield no text.
 */
@Component
class PdfTextExtractor implements TextExtractor {

    @Override
    public boolean supports(String contentType) {
        return MediaType.APPLICATION_PDF_VALUE.equals(contentType);
    }

    @Override
    public String extract(InputStream content) {
        try (PDDocument pdf = Loader.loadPDF(new RandomAccessReadBuffer(content))) {
            return new PDFTextStripper().getText(pdf);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read PDF text", exception);
        }
    }
}
