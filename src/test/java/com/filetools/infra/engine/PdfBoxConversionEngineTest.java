package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.FileFormat;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfBoxConversionEngineTest {

    @TempDir
    Path tempDir;

    @Test
    void supports_pdf_vers_image_et_texte() {
        PdfBoxConversionEngine engine = new PdfBoxConversionEngine();
        assertTrue(engine.supports(FileFormat.PDF, FileFormat.JPG));
        assertTrue(engine.supports(FileFormat.PDF, FileFormat.PNG));
        assertTrue(engine.supports(FileFormat.PDF, FileFormat.TXT));
        assertTrue(engine.supports(FileFormat.PNG, FileFormat.PDF));
        assertFalse(engine.supports(FileFormat.PDF, FileFormat.DOCX));
        assertFalse(engine.supports(FileFormat.DOCX, FileFormat.PDF));
    }

    @Test
    void pdf_vers_image_png() throws Exception {
        Path pdf = createSamplePdf(tempDir.resolve("sample.pdf"), "Hello FileTools");

        ConversionRequest request = ConversionRequest.builder(
                pdf, FileFormat.PNG, tempDir
        ).build();

        PdfBoxConversionEngine engine = new PdfBoxConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertNotNull(result.outputPath());
        assertTrue(Files.exists(result.outputPath()));
        assertTrue(result.outputPath().toString().contains("_page1.png"));
    }

    @Test
    void pdf_vers_texte() throws Exception {
        Path pdf = createSamplePdf(tempDir.resolve("sample.pdf"), "Bonjour FileTools");

        ConversionRequest request = ConversionRequest.builder(
                pdf, FileFormat.TXT, tempDir
        ).build();

        PdfBoxConversionEngine engine = new PdfBoxConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertTrue(Files.exists(result.outputPath()));
        String content = Files.readString(result.outputPath());
        assertTrue(content.contains("Bonjour FileTools"));
    }

    @Test
    void image_vers_pdf() throws Exception {
        Path img = createTestImage(tempDir.resolve("test.png"));

        ConversionRequest request = ConversionRequest.builder(
                img, FileFormat.PDF, tempDir
        ).build();

        PdfBoxConversionEngine engine = new PdfBoxConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertTrue(Files.exists(result.outputPath()));
        // Le PDF de sortie doit être lisible
        try (PDDocument doc = PDDocument.load(result.outputPath().toFile())) {
            assertEquals(1, doc.getNumberOfPages());
        }
    }

    // -------- helpers --------
    private Path createSamplePdf(Path path, String text) throws Exception {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.newLineAtOffset(50, 700);
                cs.showText(text);
                cs.endText();
            }
            doc.save(path.toFile());
        }
        return path;
    }

    private Path createTestImage(Path path) throws Exception {
        BufferedImage img = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.GREEN);
        g.fillRect(0, 0, 200, 200);
        g.dispose();
        ImageIO.write(img, "png", path.toFile());
        return path;
    }
}