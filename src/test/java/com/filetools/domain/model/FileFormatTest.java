package com.filetools.domain.model;

import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FileFormatTest {

    @Test
    void detectsPdfFromExtension() {
        assertEquals(FileFormat.PDF, FileFormat.detectFromPath(Paths.get("document.pdf")));
    }

    @Test
    void detectsPngFromExtension() {
        assertEquals(FileFormat.PNG, FileFormat.detectFromPath(Paths.get("image.PNG")));
    }

    @Test
    void returnsUnknownForNoExtension() {
        assertEquals(FileFormat.UNKNOWN, FileFormat.detectFromPath(Paths.get("README")));
    }

    @Test
    void returnsUnknownForUnsupportedExtension() {
        assertEquals(FileFormat.UNKNOWN, FileFormat.detectFromPath(Paths.get("archive.zip")));
    }
}