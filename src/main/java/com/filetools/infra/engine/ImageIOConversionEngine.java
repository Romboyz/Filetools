package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionEngine;
import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.EngineCapabilities;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.FileFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Moteur de conversion d'images via Java ImageIO + webp-imageio.
 * Conversions supportées : JPG, JPEG, PNG, BMP, TIFF, WEBP (aller-retour).
 */
public class ImageIOConversionEngine implements ConversionEngine {

    private static final Logger LOG = LoggerFactory.getLogger(ImageIOConversionEngine.class);

    private static final Set<FileFormat> SUPPORTED = Set.of(
            FileFormat.JPG, FileFormat.JPEG, FileFormat.PNG,
            FileFormat.BMP, FileFormat.TIFF, FileFormat.WEBP
    );

    @Override
    public boolean supports(FileFormat source, FileFormat target) {
        return SUPPORTED.contains(source) && SUPPORTED.contains(target) && source != target;
    }

    @Override
    public EngineCapabilities capabilities() {
        return new EngineCapabilities(
                "ImageIO",
                true,
                List.of("Pas de conversion vers PDF (utiliser PdfBox)",
                        "Préserve les couleurs et dimensions")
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
            FileFormat targetFormat = request.targetFormat();
            if (!SUPPORTED.contains(targetFormat)) {
                throw new ConversionException("Format cible non supporté par ImageIO : " + targetFormat);
            }

            listener.onProgress(0.1, "Lecture de l'image source");
            BufferedImage image = ImageIO.read(source.toFile());
            if (image == null) {
                throw new ConversionException("Image illisible ou format non reconnu : " + source);
            }

            listener.onProgress(0.5, "Conversion vers " + targetFormat);
            String outName = buildOutputName(source, targetFormat);
            Path destDir = request.destinationDir();
            Files.createDirectories(destDir);
            Path output = destDir.resolve(outName);

            String formatName = toImageIOFormat(targetFormat);
            boolean written = ImageIO.write(image, formatName, output.toFile());
            if (!written) {
                throw new ConversionException("Aucun writer ImageIO pour le format " + formatName);
            }

            listener.onProgress(1.0, "Conversion terminée");
            long duration = System.currentTimeMillis() - start;
            LOG.info("Image convertie : {} -> {} en {} ms", source, output, duration);

            return new ConversionResult(output, ConversionResult.Status.SUCCESS, List.of(), duration);
        } catch (ConversionException e) {
            throw e;
        } catch (Exception e) {
            throw new ConversionException("Échec de la conversion d'image", e);
        }
    }

    private String buildOutputName(Path source, FileFormat target) {
        String base = source.getFileName().toString();
        int dot = base.lastIndexOf('.');
        if (dot > 0) {
            base = base.substring(0, dot);
        }
        return base + "." + target.extension().orElse("img");
    }

    private String toImageIOFormat(FileFormat format) {
        return switch (format) {
            case JPG, JPEG -> "jpg";
            case PNG -> "png";
            case BMP -> "bmp";
            case TIFF -> "tiff";
            case WEBP -> "webp";
            default -> format.name().toLowerCase(Locale.ROOT);
        };
    }
}