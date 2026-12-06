package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionEngine;
import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.EngineCapabilities;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.FileFormat;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hslf.usermodel.HSLFSlideShow;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.sl.usermodel.SlideShow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * Moteur Office via Apache POI.
 * Supporte uniquement les conversions vers des formats "pauvres" (TXT, CSV)
 * qui ne nécessitent pas de rendu de mise en page.
 *
 * Pour DOCX->PDF, XLSX->PDF, PPTX->PDF, utiliser LibreOfficeConversionEngine.
 */
public class PoiConversionEngine implements ConversionEngine {

    private static final Logger LOG = LoggerFactory.getLogger(PoiConversionEngine.class);

    private static final Set<FileFormat> WORD_FORMATS = Set.of(
            FileFormat.DOC, FileFormat.DOCX);

    private static final Set<FileFormat> EXCEL_FORMATS = Set.of(
            FileFormat.XLS, FileFormat.XLSX);

    private static final Set<FileFormat> PPT_FORMATS = Set.of(
            FileFormat.PPT, FileFormat.PPTX);

    @Override
    public boolean supports(FileFormat source, FileFormat target) {
        if (source == target) return false;
        if (WORD_FORMATS.contains(source) && target == FileFormat.TXT) return true;
        if (EXCEL_FORMATS.contains(source) && target == FileFormat.CSV) return true;
        if (PPT_FORMATS.contains(source) && target == FileFormat.TXT) return true;
        return false;
    }

    @Override
    public EngineCapabilities capabilities() {
        return new EngineCapabilities(
                "Apache POI",
                false,
                List.of("DOCX/XLSX/PPTX -> PDF non supporté par POI (utiliser LibreOffice)",
                        "Conversion vers TXT/CSV : mise en page non préservée")
        );
    }

    @Override
    public ConversionResult convert(ConversionRequest request, ProgressListener listener)
            throws ConversionException {
        long start = System.currentTimeMillis();
        try {
            Path source = request.source();
            if (!Files.exists(source)) {
                throw new ConversionException("Fichier source introuvable : " + source);
            }
            FileFormat sourceFormat = FileFormat.detectFromPath(source);
            FileFormat target = request.targetFormat();
            Files.createDirectories(request.destinationDir());

            Path output;
            if (WORD_FORMATS.contains(sourceFormat) && target == FileFormat.TXT) {
                listener.onProgress(0.3, "Extraction du texte Word");
                output = wordToText(source, request.destinationDir(), sourceFormat);
            } else if (EXCEL_FORMATS.contains(sourceFormat) && target == FileFormat.CSV) {
                listener.onProgress(0.3, "Extraction du tableur");
                output = excelToCsv(source, request.destinationDir(), sourceFormat);
            } else if (PPT_FORMATS.contains(sourceFormat) && target == FileFormat.TXT) {
                listener.onProgress(0.3, "Extraction du texte PowerPoint");
                output = pptToText(source, request.destinationDir(), sourceFormat);
            } else {
                throw new ConversionException("Conversion POI non supportée : "
                        + sourceFormat + " -> " + target);
            }

            listener.onProgress(1.0, "Conversion terminée");
            long duration = System.currentTimeMillis() - start;
            LOG.info("POI {} -> {} en {} ms", sourceFormat, target, duration);
            return new ConversionResult(output, ConversionResult.Status.SUCCESS,
                    List.of(), duration);
        } catch (ConversionException e) {
            throw e;
        } catch (Exception e) {
            throw new ConversionException("Échec de la conversion Office", e);
        }
    }

    // -------- Word -> TXT --------
    private Path wordToText(Path source, Path destDir, FileFormat format) throws Exception {
        String text;
        try (InputStream in = Files.newInputStream(source)) {
            if (format == FileFormat.DOCX) {
                try (XWPFDocument doc = new XWPFDocument(in);
                     XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
                    text = extractor.getText();
                }
            } else {
                try (HWPFDocument doc = new HWPFDocument(in);
                     WordExtractor extractor = new WordExtractor(doc)) {
                    text = extractor.getText();
                }
            }
        }
        Path out = destDir.resolve(stripExtension(source.getFileName().toString()) + ".txt");
        Files.writeString(out, text, StandardCharsets.UTF_8);
        return out;
    }

    // -------- Excel -> CSV --------
    private Path excelToCsv(Path source, Path destDir, FileFormat format) throws Exception {
        StringBuilder csv = new StringBuilder();
        try (InputStream in = Files.newInputStream(source);
             Workbook workbook = format == FileFormat.XLSX
                     ? new XSSFWorkbook(in)
                     : new HSSFWorkbook(in)) {

            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                if (s > 0) csv.append("\n");
                for (Row row : sheet) {
                    boolean first = true;
                    for (Cell cell : row) {
                        if (!first) csv.append(',');
                        csv.append(escapeCsv(cellToString(cell)));
                        first = false;
                    }
                    csv.append('\n');
                }
            }
        }
        Path out = destDir.resolve(stripExtension(source.getFileName().toString()) + ".csv");
        Files.writeString(out, csv.toString(), StandardCharsets.UTF_8);
        return out;
    }

    private String cellToString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // -------- PowerPoint -> TXT --------
    private Path pptToText(Path source, Path destDir, FileFormat format) throws Exception {
        StringBuilder text = new StringBuilder();
        try (InputStream in = Files.newInputStream(source)) {
            if (format == FileFormat.PPTX) {
                try (XMLSlideShow slideShow = new XMLSlideShow(in)) {
                    int slideNum = 1;
                    for (XSLFSlide slide : slideShow.getSlides()) {
                        text.append("=== Slide ").append(slideNum++).append(" ===\n");
                        for (XSLFShape shape : slide.getShapes()) {
                            if (shape instanceof XSLFTextShape textShape) {
                                text.append(textShape.getText()).append('\n');
                            }
                        }
                        text.append('\n');
                    }
                }
            } else {
                try (HSLFSlideShow slideShow = new HSLFSlideShow(in)) {
                    SlideShow<?, ?> show = slideShow;
                    int slideNum = 1;
                    for (var slide : slideShow.getSlides()) {
                        text.append("=== Slide ").append(slideNum++).append(" ===\n");
                        slide.getShapes().forEach(shape -> {
                            if (shape instanceof org.apache.poi.hslf.usermodel.HSLFTextShape ts) {
                                text.append(ts.getText()).append('\n');
                            }
                        });
                        text.append('\n');
                    }
                }
            }
        }
        Path out = destDir.resolve(stripExtension(source.getFileName().toString()) + ".txt");
        Files.writeString(out, text.toString(), StandardCharsets.UTF_8);
        return out;
    }

    private String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}