package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.FileFormat;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LibreOfficeConversionEngineTest {

    @TempDir
    Path tempDir;

    private LibreOfficeLocator locator;

    @BeforeEach
    void setUp() {
        locator = new LibreOfficeLocator();
    }

    @Test
    void supports_siLibreOfficeInstalle() {
        Assumptions.assumeTrue(locator.isAvailable(),
                "LibreOffice non installé, test ignoré");
        LibreOfficeConversionEngine engine = new LibreOfficeConversionEngine();
        assertTrue(engine.supports(FileFormat.DOCX, FileFormat.PDF));
        assertTrue(engine.supports(FileFormat.PDF, FileFormat.DOCX));
        assertTrue(engine.supports(FileFormat.XLSX, FileFormat.PDF));
        assertFalse(engine.supports(FileFormat.DOCX, FileFormat.DOCX));
    }

    @Test
    void docx_vers_pdf_siLibreOfficeInstalle() throws Exception {
        Assumptions.assumeTrue(locator.isAvailable(),
                "LibreOffice non installé, test ignoré");

        Path docx = createDocx(tempDir.resolve("test.docx"), "Bonjour FileTools");

        ConversionRequest request = ConversionRequest.builder(
                docx, FileFormat.PDF, tempDir
        ).build();

        LibreOfficeConversionEngine engine = new LibreOfficeConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertTrue(Files.exists(result.outputPath()));
        assertTrue(result.outputPath().toString().endsWith(".pdf"));

        // Vérifier que le PDF est lisible
        try (org.apache.pdfbox.pdmodel.PDDocument doc =
                     org.apache.pdfbox.pdmodel.PDDocument.load(result.outputPath().toFile())) {
            assertTrue(doc.getNumberOfPages() >= 1);
        }
    }

    @Test
    void sansLibreOffice_leveException() {
        LibreOfficeConversionEngine engine = new LibreOfficeConversionEngine(null);
        assertThrows(com.filetools.domain.engine.ConversionException.class,
                () -> engine.convert(
                        ConversionRequest.builder(
                                tempDir.resolve("x.docx"), FileFormat.PDF, tempDir).build(),
                        ProgressListener.NONE));
    }

    private Path createDocx(Path path, String text) throws Exception {
        try (XWPFDocument doc = new XWPFDocument()) {
            XWPFParagraph p = doc.createParagraph();
            XWPFRun run = p.createRun();
            run.setText(text);
            try (OutputStream out = Files.newOutputStream(path)) {
                doc.write(out);
            }
        }
        return path;
    }
}