package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionException;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class OcrEngine {

    private static final Logger LOG = LoggerFactory.getLogger(OcrEngine.class);
    private static final int RENDER_DPI = 300; // 300 DPI est recommandé pour l'OCR

    private final Tesseract tesseract;

    public OcrEngine() {
        this.tesseract = new Tesseract();
        // Configuration de Tesseract
        // Tesseract est installé dans C:\Program Files\Tesseract-OCR
        tesseract.setDatapath("C:\\Program Files\\Tesseract-OCR\\tessdata");
        tesseract.setLanguage("fra+eng"); // Français + Anglais par défaut
    }

    /**
     * Effectue l'OCR sur un PDF (toutes les pages) et retourne le texte extrait.
     */
    public String ocrPdf(Path source) throws ConversionException {
        StringBuilder fullText = new StringBuilder();
        try (PDDocument document = PDDocument.load(source.toFile())) {
            PDFRenderer renderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();
            
            for (int i = 0; i < pageCount; i++) {
                LOG.info("OCR page {}/{}", i + 1, pageCount);
                // Rendre la page en image haute résolution
                BufferedImage image = renderer.renderImageWithDPI(i, RENDER_DPI);
                
                // Écrire temporairement l'image pour Tesseract
                Path tempImage = Files.createTempFile("ocr_page_", ".png");
                try {
                    ImageIO.write(image, "png", tempImage.toFile());
                    String pageText = tesseract.doOCR(tempImage.toFile());
                    fullText.append(pageText).append("\n\n");
                } finally {
                    Files.deleteIfExists(tempImage);
                }
            }
            return fullText.toString();
        } catch (Exception e) {
            throw new ConversionException("Échec de l'OCR du PDF", e);
        }
    }

    /**
     * Effectue l'OCR sur une image et retourne le texte extrait.
     */
    public String ocrImage(Path source) throws ConversionException {
        try {
            return tesseract.doOCR(source.toFile());
        } catch (TesseractException e) {
            throw new ConversionException("Échec de l'OCR de l'image", e);
        }
    }
}