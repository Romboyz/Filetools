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

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

/**
 * Moteur de conversion PDF -> DOCX via PDF -> TXT -> DOCX.
 * Utilise des noms de fichiers temporaires SANS ESPACES pour éviter les bugs
 * de LibreOffice avec les noms contenant des espaces.
 */
public class PdfToDocxFallbackEngine implements ConversionEngine {

    private static final Logger LOG = LoggerFactory.getLogger(PdfToDocxFallbackEngine.class);

    private final LibreOfficeConversionEngine libreOffice;
    private final PdfBoxConversionEngine pdfBox;

    public PdfToDocxFallbackEngine(LibreOfficeConversionEngine libreOffice,
                                   PdfBoxConversionEngine pdfBox) {
        this.libreOffice = libreOffice;
        this.pdfBox = pdfBox;
    }

    @Override
    public boolean supports(FileFormat source, FileFormat target) {
        return source == FileFormat.PDF && (target == FileFormat.DOCX || target == FileFormat.DOC);
    }

    @Override
    public EngineCapabilities capabilities() {
        return new EngineCapabilities(
                "PDF to Word (via texte)",
                false,
                List.of("La mise en page d'origine est perdue.",
                        "Le texte est extrait puis reformaté dans un document Word.")
        );
    }

    @Override
    public ConversionResult convert(ConversionRequest request, ProgressListener listener)
            throws ConversionException {

        LOG.info("Conversion PDF -> Word via extraction de texte (TXT)");
        listener.onProgress(0.2, "Extraction du texte du PDF…");

        Path tempDir = null;
        Path tempTxt = null;

        try {
            // 1. Créer un dossier temporaire avec un nom unique SANS ESPACES
            tempDir = Files.createTempDirectory("ft_" + UUID.randomUUID().toString().replace("-", ""));

            // 2. Extraire le texte du PDF vers un fichier TXT avec un nom SANS ESPACES
            String tempBaseName = "document_" + System.currentTimeMillis();
            Path expectedTxt = tempDir.resolve(tempBaseName + ".txt");

            // On utilise PDFBox directement pour contrôler le nom de sortie
            ConversionRequest pdfToTxt = ConversionRequest.builder(
                    request.source(), FileFormat.TXT, tempDir
            ).build();
            
            // On exécute la conversion PDF -> TXT
            pdfBox.convert(pdfToTxt, listener);
            
            // PDFBox a créé le fichier avec le nom original du PDF (avec espaces).
            // On le renomme immédiatement avec un nom sans espaces.
            String originalBaseName = stripExtension(request.source().getFileName().toString());
            Path actualTxt = tempDir.resolve(originalBaseName + ".txt");
            
            if (!Files.exists(actualTxt)) {
                // Fallback : chercher le premier .txt dans le dossier
                try (var stream = Files.list(tempDir)) {
                    actualTxt = stream.filter(p -> p.toString().endsWith(".txt"))
                            .findFirst()
                            .orElseThrow(() -> new ConversionException("Fichier TXT introuvable"));
                }
            }
            
            Files.move(actualTxt, expectedTxt, StandardCopyOption.REPLACE_EXISTING);
            tempTxt = expectedTxt;

            // 3. Convertir TXT -> DOCX via LibreOffice (avec le nom SANS ESPACES)
            listener.onProgress(0.6, "Création du document Word…");
            
            ConversionRequest txtToDocx = ConversionRequest.builder(
                    tempTxt, request.targetFormat(), request.destinationDir()
            ).build();
            
            ConversionResult wordResult = libreOffice.convert(txtToDocx, listener);

            // 4. Renommer le fichier final avec le nom original (avec espaces)
            String finalName = originalBaseName + "." + request.targetFormat().extension().orElse("docx");
            Path finalPath = request.destinationDir().resolve(finalName);
            int counter = 1;
            while (Files.exists(finalPath)) {
                finalPath = request.destinationDir().resolve(
                        originalBaseName + "_" + counter + "." + request.targetFormat().extension().orElse("docx"));
                counter++;
            }
            
            Files.move(wordResult.outputPath(), finalPath, StandardCopyOption.REPLACE_EXISTING);

            listener.onProgress(1.0, "Conversion terminée");

            return new ConversionResult(
                    finalPath,
                    ConversionResult.Status.PARTIAL,
                    List.of("Mise en page d'origine perdue."),
                    wordResult.durationMs()
            );

        } catch (Exception e) {
            throw new ConversionException("Échec de la conversion PDF -> Word", e);
        } finally {
            // Nettoyage du dossier temporaire
            if (tempDir != null) {
                try {
                    Files.walk(tempDir)
                         .sorted((a, b) -> b.compareTo(a))
                         .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
                } catch (Exception ignored) {}
            }
        }
    }

    private String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}