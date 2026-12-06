package com.filetools.domain.engine;

import java.nio.file.Path;
import java.util.List;

/**
 * Résultat immuable d'une conversion.
 */
public final class ConversionResult {

    public enum Status { SUCCESS, PARTIAL, FAILED }

    private final Path outputPath;
    private final Status status;
    private final List<String> warnings;
    private final long durationMs;

    public ConversionResult(Path outputPath, Status status, List<String> warnings, long durationMs) {
        this.outputPath = outputPath;
        this.status = status;
        this.warnings = List.copyOf(warnings);
        this.durationMs = durationMs;
    }

    public Path outputPath() { return outputPath; }
    public Status status() { return status; }
    public List<String> warnings() { return warnings; }
    public long durationMs() { return durationMs; }
}