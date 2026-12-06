package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionEngine;
import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.EngineCapabilities;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.FileFormat;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Moteur PDF via Apache PDFBox.
 * Supporte :
 *  - PDF -> images (JPG/PNG), page par page
 *  - images (JPG/PNG/BMP/TIFF/WEBP) -> PDF
 *  - PDF -> texte (TXT)
 */
public class PdfBoxConversionEngine implements ConversionEngine {

    private static final Logger LOG = LoggerFactory.getLogger(PdfBoxConversionEngine.class);

    private static final Set<FileFormat> IMAGE_FORMATS = Set.of(
            FileFormat.JPG, FileFormat.JPEG, FileFormat.PNG,
            FileFormat.BMP, FileFormat.TIFF, FileFormat.WEBP
    );

    private static final int RENDER_DPI = 150;

    @Override
    public boolean supports(FileFormat source, FileFormat target) {
        if (source == target) return false;
        if (source == FileFormat.PDF && (target == FileFormat.JPG || target == FileFormat.PNG
                || target == FileFormat.TXT)) {
            return true;
        }
        return IMAGE_FORMATS.contains(source) && target == FileFormat.PDF;
    }

    @Override
    public EngineCapabilities capabilities() {
        return new EngineCapabilities(
                "PDFBox",
                true,
                List.of("PDF -> Word/Excel/PowerPoint non supporté par PDFBox (utiliser LibreOffice)",
                        "PDF scannés : le texte nécessite un OCR (Tess4J)")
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
            FileFormat target = request.targetFormat();
            FileFormat sourceFormat = com.filetools.domain.model.FileFormat.detectFromPath(source);

            Files.createDirectories(request.destinationDir());

            if (sourceFormat == FileFormat.PDF && (target == FileFormat.JPG || target == FileFormat.PNG)) {
                return pdfToImages(source, target, request.destinationDir(), listener, start);
            }
            if (sourceFormat == FileFormat.PDF && target == FileFormat.TXT) {
                return pdfToText(source, request.destinationDir(), listener, start);
            }
            if (IMAGE_FORMATS.contains(sourceFormat) && target == FileFormat.PDF) {
                return imageToPdf(source, request.destinationDir(), listener, start);
            }
            throw new ConversionException("Conversion non supportée : "
                    + sourceFormat + " -> " + target);
        } catch (ConversionException e) {
            throw e;
        } catch (Exception e) {
            throw new ConversionException("Échec de la conversion PDF", e);
        }
    }

    // -------- PDF -> images --------
    private ConversionResult pdfToImages(Path source, FileFormat target,
                                         Path destDir, ProgressListener listener,
                                         long start) throws Exception {
        try (PDDocument doc = PDDocument.load(source.toFile())) {
            int pageCount = doc.getNumberOfPages();
            PDFRenderer renderer = new PDFRenderer(doc);
            ImageType imageType = target == FileFormat.PNG ? ImageType.RGB : ImageType.RGB;
            String ext = target == FileFormat.PNG ? "png" : "jpg";
            String baseName = stripExtension(source.getFileName().toString());

            Path lastOutput = null;
            for (int i = 0; i < pageCount; i++) {
                listener.onProgress((double) i / pageCount,
                        "Rendu page " + (i + 1) + "/" + pageCount);
                BufferedImage img = renderer.renderImageWithDPI(i, RENDER_DPI, imageType);
                Path out = destDir.resolve(baseName + "_page" + (i + 1) + "." + ext);
                ImageIO.write(img, ext, out.toFile());
                lastOutput = out;
            }
            listener.onProgress(1.0, "Conversion terminée");
            long duration = System.currentTimeMillis() - start;
            LOG.info("PDF -> {} pages converties en {} ms", pageCount, duration);
            return new ConversionResult(lastOutput, ConversionResult.Status.SUCCESS,
                    List.of(), duration);
        }
    }

    // -------- PDF -> texte --------
    private ConversionResult pdfToText(Path source, Path destDir,
                                       ProgressListener listener, long start) throws Exception {
        listener.onProgress(0.2, "Extraction du texte");
        try (PDDocument doc = PDDocument.load(source.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(doc);
            String baseName = stripExtension(source.getFileName().toString());
            Path out = destDir.resolve(baseName + ".txt");
            Files.writeString(out, text, StandardCharsets.UTF_8);
            listener.onProgress(1.0, "Extraction terminée");
            long duration = System.currentTimeMillis() - start;
            LOG.info("PDF -> TXT en {} ms ({} caractères)", duration, text.length());
            return new ConversionResult(out, ConversionResult.Status.SUCCESS,
                    List.of(), duration);
        }
    }

    // -------- Image(s) -> PDF --------
    private ConversionResult imageToPdf(Path source, Path destDir,
                                        ProgressListener listener, long start) throws Exception {
        listener.onProgress(0.2, "Lecture de l'image");
        BufferedImage img = ImageIO.read(source.toFile());
        if (img == null) {
            throw new ConversionException("Image illisible : " + source);
        }

        String baseName = stripExtension(source.getFileName().toString());
        Path out = destDir.resolve(baseName + ".pdf");

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(new PDRectangle(img.getWidth(), img.getHeight()));
            doc.addPage(page);

            Path tempImg = Files.createTempFile("filetools-img-", ".png");
            try {
                ImageIO.write(img, "png", tempImg.toFile());
                PDImageXObject pdImage = PDImageXObject.createFromFileByContent(
                        tempImg.toFile(), doc);
                try (PDPageContentStream stream = new PDPageContentStream(doc, page)) {
                    stream.drawImage(pdImage, 0, 0, img.getWidth(), img.getHeight());
                }
            } finally {
                Files.deleteIfExists(tempImg);
            }

            doc.save(out.toFile());
        }

        listener.onProgress(1.0, "Conversion terminée");
        long duration = System.currentTimeMillis() - start;
        LOG.info("Image -> PDF en {} ms", duration);
        return new ConversionResult(out, ConversionResult.Status.SUCCESS,
                List.of(), duration);
    }

    private String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}