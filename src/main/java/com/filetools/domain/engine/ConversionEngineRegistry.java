package com.filetools.domain.engine;

import com.filetools.domain.model.FileFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConversionEngineRegistry {

    private static final Logger LOG = LoggerFactory.getLogger(ConversionEngineRegistry.class);
    private final List<ConversionEngine> engines = new ArrayList<>();

    public void register(ConversionEngine engine) {
        if (engine != null) {
            engines.add(engine);
            LOG.info("Moteur enregistré : {}", engine.capabilities().name());
        }
    }

    public Optional<ConversionEngine> selectEngine(FileFormat source, FileFormat target) {
        // 1. Règles d'exclusion strictes
        if (isUnsupported(source, target)) {
            // EXCEPTION : Si la cible est DOCX et la source est PDF, on regarde si un
            // moteur spécial (comme PdfToDocxFallbackEngine) est présent.
            if (!(source == FileFormat.PDF && target == FileFormat.DOCX)) {
                return Optional.empty();
            }
        }

        // 2. On cherche le premier moteur qui dit "oui"
        for (ConversionEngine engine : engines) {
            if (engine.supports(source, target)) {
                return Optional.of(engine);
            }
        }
        return Optional.empty();
    }

    private boolean isUnsupported(FileFormat source, FileFormat target) {
        if (source == FileFormat.PDF) {
            return switch (target) {
                case DOC, DOCX, XLS, XLSX, PPT, PPTX, ODT, ODS, ODP -> true;
                default -> false;
            };
        }
        if (isImage(source)) {
            return switch (target) {
                case DOC, DOCX, XLS, XLSX, PPT, PPTX, TXT, CSV, ODT, ODS, ODP -> true;
                default -> false;
            };
        }
        if (isOffice(source)) {
            return isImage(target);
        }
        return false;
    }

    private boolean isImage(FileFormat f) {
        return f == FileFormat.JPG || f == FileFormat.JPEG || f == FileFormat.PNG
                || f == FileFormat.WEBP || f == FileFormat.BMP || f == FileFormat.TIFF;
    }

    private boolean isOffice(FileFormat f) {
        return switch (f) {
            case DOC, DOCX, XLS, XLSX, PPT, PPTX, ODT, ODS, ODP, RTF -> true;
            default -> false;
        };
    }

    public ConversionEngine requireEngine(FileFormat source, FileFormat target) throws ConversionException {
        return selectEngine(source, target).orElseThrow(
                () -> new ConversionException("Aucun moteur ne supporte la conversion " + source + " -> " + target));
    }

    public boolean supports(FileFormat source, FileFormat target) {
        return selectEngine(source, target).isPresent();
    }

    public List<ConversionEngine> engines() {
        return List.copyOf(engines);
    }
}