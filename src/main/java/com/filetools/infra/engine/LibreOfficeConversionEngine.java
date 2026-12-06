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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class LibreOfficeConversionEngine implements ConversionEngine {

    private static final Logger LOG = LoggerFactory.getLogger(LibreOfficeConversionEngine.class);
    private static final long TIMEOUT_SECONDS = 180;

    private final Path sofficePath;

    public LibreOfficeConversionEngine(Path sofficePath) {
        this.sofficePath = sofficePath;
    }

    public LibreOfficeConversionEngine() {
        this(new LibreOfficeLocator().find().orElse(null));
    }

    @Override
    public boolean supports(FileFormat source, FileFormat target) {
        if (sofficePath == null || source == target) return false;
        return isOfficeOrPdf(source) && isOfficeOrPdf(target);
    }

    private boolean isOfficeOrPdf(FileFormat f) {
        return switch (f) {
            case PDF, DOC, DOCX, ODT, RTF, TXT,
                 XLS, XLSX, ODS, CSV,
                 PPT, PPTX, ODP -> true;
            default -> false;
        };
    }

    @Override
    public EngineCapabilities capabilities() {
        return new EngineCapabilities(
                "LibreOffice (headless)",
                true,
                List.of("Nécessite LibreOffice installé",
                        "PDF -> DOCX via TXT -> DOCX")
        );
    }

    @Override
    public ConversionResult convert(ConversionRequest request, ProgressListener listener)
            throws ConversionException {
        if (sofficePath == null) {
            throw new ConversionException("LibreOffice non installé.");
        }

        long start = System.currentTimeMillis();
        Path tempDir = null;
        Path profileDir = null;
        try {
            Path source = request.source();
            if (!Files.exists(source)) {
                throw new ConversionException("Fichier source introuvable : " + source);
            }
            FileFormat target = request.targetFormat();
            Path destDir = request.destinationDir();
            Files.createDirectories(destDir);

            listener.onProgress(0.1, "Préparation de LibreOffice");
            String targetExt = target.extension().orElseThrow(
                    () -> new ConversionException("Format cible sans extension : " + target));

            tempDir = Files.createTempDirectory("ft_lo_out_");
            profileDir = Files.createTempDirectory("ft_lo_profile_");

            String baseName = stripExtension(source.getFileName().toString());
            Path loTempOutput = tempDir.resolve(baseName + "." + targetExt);

            // Filtre SANS guillemets : LibreOffice choisit le filtre par défaut pour l'extension
            String convertToValue = targetExt;

            ProcessBuilder pb = new ProcessBuilder(
                    sofficePath.toString(),
                    "-env:UserInstallation=" + profileDir.toUri().toString(),
                    "--headless",
                    "--norestore",
                    "--convert-to", convertToValue,
                    "--outdir", tempDir.toAbsolutePath().toString(),
                    source.toAbsolutePath().toString()
            );
            pb.redirectErrorStream(true);

            listener.onProgress(0.3, "Conversion en cours");
            Process process = pb.start();

            StringBuilder processOutput = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    processOutput.append(line).append('\n');
                }
            }

            boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new ConversionException("Timeout LibreOffice (" + TIMEOUT_SECONDS + "s)");
            }
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                LOG.error("LibreOffice exit={} output={}", exitCode, processOutput);
                throw new ConversionException("LibreOffice a échoué (code " + exitCode + ") : "
                        + abbreviate(processOutput.toString()));
            }

            if (!Files.exists(loTempOutput)) {
                LOG.error("Fichier temporaire introuvable. Output={}", processOutput);
                throw new ConversionException("Fichier de sortie introuvable : " + loTempOutput);
            }

            // Gérer les collisions de noms dans le dossier final
            Path finalOutput = destDir.resolve(baseName + "." + targetExt);
            int counter = 1;
            while (Files.exists(finalOutput)) {
                finalOutput = destDir.resolve(baseName + "_" + counter + "." + targetExt);
                counter++;
            }

            Files.move(loTempOutput, finalOutput, StandardCopyOption.REPLACE_EXISTING);

            listener.onProgress(1.0, "Conversion terminée");
            long duration = System.currentTimeMillis() - start;
            LOG.info("LibreOffice {} -> {} en {} ms", source, finalOutput, duration);

            return new ConversionResult(finalOutput, ConversionResult.Status.SUCCESS,
                    List.of(), duration);

        } catch (ConversionException e) {
            throw e;
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConversionException("Erreur LibreOffice", e);
        } finally {
            cleanQuietly(profileDir);
            cleanQuietly(tempDir);
        }
    }

    private void cleanQuietly(Path dir) {
        if (dir == null) return;
        try {
            Files.walk(dir)
                 .sorted((a, b) -> b.compareTo(a))
                 .forEach(p -> { try { Files.deleteIfExists(p); } catch (IOException ignored) {} });
        } catch (IOException ignored) {}
    }

    private String abbreviate(String s) {
        if (s == null) return "";
        s = s.trim();
        return s.length() <= 300 ? s : s.substring(0, 300) + "…";
    }

    private String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}