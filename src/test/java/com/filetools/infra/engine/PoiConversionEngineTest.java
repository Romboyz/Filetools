package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.FileFormat;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PoiConversionEngineTest {

    @TempDir
    Path tempDir;

    @Test
    void supports_docx_txt_et_xlsx_csv() {
        PoiConversionEngine engine = new PoiConversionEngine();
        assertTrue(engine.supports(FileFormat.DOCX, FileFormat.TXT));
        assertTrue(engine.supports(FileFormat.DOC, FileFormat.TXT));
        assertTrue(engine.supports(FileFormat.XLSX, FileFormat.CSV));
        assertTrue(engine.supports(FileFormat.XLS, FileFormat.CSV));
        assertTrue(engine.supports(FileFormat.PPTX, FileFormat.TXT));
        // Non supporté par POI
        assertFalse(engine.supports(FileFormat.DOCX, FileFormat.PDF));
        assertFalse(engine.supports(FileFormat.PDF, FileFormat.DOCX));
    }

    @Test
    void docx_vers_txt() throws Exception {
        Path docx = createDocx(tempDir.resolve("test.docx"), "Hello FileTools POI");

        ConversionRequest request = ConversionRequest.builder(
                docx, FileFormat.TXT, tempDir
        ).build();

        PoiConversionEngine engine = new PoiConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertTrue(Files.exists(result.outputPath()));
        String content = Files.readString(result.outputPath());
        assertTrue(content.contains("Hello FileTools POI"));
    }

    @Test
    void xlsx_vers_csv() throws Exception {
        Path xlsx = createXlsx(tempDir.resolve("test.xlsx"));

        ConversionRequest request = ConversionRequest.builder(
                xlsx, FileFormat.CSV, tempDir
        ).build();

        PoiConversionEngine engine = new PoiConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        String content = Files.readString(result.outputPath());
        assertTrue(content.contains("Nom,Prenom"));
        assertTrue(content.contains("Dupont,Jean"));
    }

    // -------- helpers --------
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

    private Path createXlsx(Path path) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            var sheet = wb.createSheet("Donnees");
            var header = sheet.createRow(0);
            header.createCell(0).setCellValue("Nom");
            header.createCell(1).setCellValue("Prenom");
            var row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue("Dupont");
            row1.createCell(1).setCellValue("Jean");
            try (OutputStream out = Files.newOutputStream(path)) {
                wb.write(out);
            }
        }
        return path;
    }
}