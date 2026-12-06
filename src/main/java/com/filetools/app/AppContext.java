package com.filetools.app;

import com.filetools.domain.engine.ConversionEngineRegistry;
import com.filetools.domain.model.Historique;
import com.filetools.infra.engine.*;
import com.filetools.infra.persistence.DatabaseManager;
import com.filetools.infra.persistence.SqliteHistoryRepository;
import com.filetools.service.conversion.ConversionService;
import com.filetools.service.pdf.DocumentService;
import com.filetools.service.pdf.OcrService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppContext {

    private static final Logger LOG = LoggerFactory.getLogger(AppContext.class);
    private static AppContext instance;

    private DatabaseManager databaseManager;
    private Historique historique;
    private ConversionEngineRegistry registry;
    private ConversionService conversionService;
    private DocumentService documentService;
    private OcrService ocrService;

    private AppContext() {}

    public static synchronized AppContext get() {
        if (instance == null) {
            instance = new AppContext();
            instance.initialize();
        }
        return instance;
    }

    private void initialize() {
        try {
            Path dbPath = Paths.get(System.getProperty("user.home"), ".filetools", "filetools.db");
            Files.createDirectories(dbPath.getParent());
            databaseManager = DatabaseManager.forFile(dbPath.toString());
            databaseManager.runSchema();
            historique = new Historique(new SqliteHistoryRepository(databaseManager));

            registry = new ConversionEngineRegistry();
            
            // --- Enregistrement des moteurs ---
            LibreOfficeConversionEngine loEngine = null;
            if (new LibreOfficeLocator().isAvailable()) {
                loEngine = new LibreOfficeConversionEngine();
                LOG.info("LibreOffice disponible.");
            }

            // PrioritÃƒÆ’Ã‚Â© 1 : Le Fallback (uniquement pour PDF -> DOCX)
            if (loEngine != null) {
                PdfBoxConversionEngine pdfBox = new PdfBoxConversionEngine();
                registry.register(new PdfToDocxFallbackEngine(loEngine, pdfBox));
            }

            // PrioritÃƒÆ’Ã‚Â© 2 : Moteurs standards
            registry.register(new ImageIOConversionEngine());
            registry.register(new PdfBoxConversionEngine());
            registry.register(new PoiConversionEngine());
            if (loEngine != null) {
                registry.register(loEngine);
            }

            conversionService = new ConversionService(registry, historique);
            documentService = new DocumentService(new PdfBoxDocumentEngine(), historique);
            ocrService = new OcrService(new OcrEngine(), historique);
            LOG.info("AppContext initialisÃƒÆ’Ã‚Â© avec succÃƒÆ’Ã‚Â¨s ({} moteurs enregistrÃƒÆ’Ã‚Â©s)", registry.engines().size());
        } catch (Exception e) {
            LOG.error("ÃƒÆ’Ã¢â‚¬Â°chec de l'initialisation d'AppContext", e);
            throw new IllegalStateException("Impossible d'initialiser l'application", e);
        }
    }

    public Historique historique() { return historique; }
    public ConversionEngineRegistry registry() { return registry; }
    public ConversionService conversionService() { return conversionService; }
    public DocumentService documentService() { return documentService; }
    public OcrService ocrService() { return ocrService; }
    public DatabaseManager databaseManager() { return databaseManager; }

    public void shutdown() {
        if (conversionService != null) conversionService.shutdown();
        if (documentService != null) documentService.shutdown();
        if (ocrService != null) ocrService.shutdown();
        if (databaseManager != null) databaseManager.close();
    }
}