package com.filetools.domain.engine;

import com.filetools.domain.model.FileFormat;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Requête de conversion immuable (patron Builder).
 */
public final class ConversionRequest {

    private final Path source;
    private final FileFormat targetFormat;
    private final Path destinationDir;
    private final String outputName;
    private final Map<String, Object> options;

    private ConversionRequest(Builder b) {
        this.source = Objects.requireNonNull(b.source, "source");
        this.targetFormat = Objects.requireNonNull(b.targetFormat, "targetFormat");
        this.destinationDir = Objects.requireNonNull(b.destinationDir, "destinationDir");
        this.outputName = b.outputName;
        this.options = Collections.unmodifiableMap(new HashMap<>(b.options));
    }

    public Path source() { return source; }
    public FileFormat targetFormat() { return targetFormat; }
    public Path destinationDir() { return destinationDir; }
    public String outputName() { return outputName; }
    public Map<String, Object> options() { return options; }

    public static Builder builder(Path source, FileFormat targetFormat, Path destinationDir) {
        return new Builder(source, targetFormat, destinationDir);
    }

    public static final class Builder {
        private final Path source;
        private final FileFormat targetFormat;
        private final Path destinationDir;
        private String outputName;
        private final Map<String, Object> options = new HashMap<>();

        private Builder(Path source, FileFormat targetFormat, Path destinationDir) {
            this.source = source;
            this.targetFormat = targetFormat;
            this.destinationDir = destinationDir;
        }

        public Builder outputName(String name) {
            this.outputName = name;
            return this;
        }

        public Builder option(String key, Object value) {
            this.options.put(key, value);
            return this;
        }

        public ConversionRequest build() {
            return new ConversionRequest(this);
        }
    }
}