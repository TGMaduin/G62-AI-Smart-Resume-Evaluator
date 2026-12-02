package se.lexicon.resumeevaluator.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import se.lexicon.resumeevaluator.exception.InvalidDocumentException;

import java.io.IOException;

@Service
public class PdfExtractionService {

    public String extractText(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidDocumentException(
                    "PDF file is required");
        }

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);

            String text = stripper.getText(document).strip();

            if (text.isBlank()) {
                throw new InvalidDocumentException(
                        "PDF contains no readable text");
            }

            return text;

        } catch (IOException exception) {
            throw new InvalidDocumentException(
                    "Unable to read PDF file",
                    exception);
        }
    }
}