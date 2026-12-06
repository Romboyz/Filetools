package com.filetools.domain.engine;

import com.filetools.domain.model.FileFormat;
import com.filetools.infra.engine.ImageIOConversionEngine;
import com.filetools.infra.engine.PdfBoxConversionEngine;
import com.filetools.infra.engine.PoiConversionEngine;
import com.filetools.infra.engine.LibreOfficeConversionEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConversionEngineRegistryTest {

    private ConversionEngineRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new ConversionEngineRegistry();
        registry.register(new ImageIOConversionEngine());
        registry.register(new PdfBoxConversionEngine());
        registry.register(new PoiConversionEngine());
        // On simule la présence de LibreOffice pour tester les règles
        registry.register(new LibreOfficeConversionEngine(java.nio.file.Paths.get("dummy")));
    }

    @Test
    void autoriseLesConversionsValides() {
        assertTrue(registry.supports(FileFormat.PNG, FileFormat.JPG));
        assertTrue(registry.supports(FileFormat.PDF, FileFormat.TXT));
        assertTrue(registry.supports(FileFormat.DOCX, FileFormat.PDF));
        assertTrue(registry.supports(FileFormat.XLSX, FileFormat.CSV));
    }

    @Test
    void refusePdfVersWord() {
        // C'est la correction principale : PDF -> DOCX doit être refusé
        assertFalse(registry.supports(FileFormat.PDF, FileFormat.DOCX));
        assertFalse(registry.supports(FileFormat.PDF, FileFormat.DOC));
        assertFalse(registry.supports(FileFormat.PDF, FileFormat.XLSX));
        assertFalse(registry.supports(FileFormat.PDF, FileFormat.PPTX));
    }

    @Test
    void refuseImageVersTexte() {
        assertFalse(registry.supports(FileFormat.PNG, FileFormat.TXT));
        assertFalse(registry.supports(FileFormat.JPG, FileFormat.DOCX));
    }
}