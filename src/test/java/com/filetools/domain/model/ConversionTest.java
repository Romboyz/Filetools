package com.filetools.domain.model;

import com.filetools.domain.engine.ConversionRequest;
import com.filetools.infra.engine.ImageIOConversionEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConversionTest {

    @TempDir
    Path tempDir;

    @Test
    void convertir_executeViaMoteurEtMetAJourStatut() throws Exception {
        Path source = createTestImage(tempDir.resolve("test.png"), "png");

        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.JPG, tempDir
        ).build();

        Conversion conversion = new Conversion(
                "PNG", "JPG", new ImageIOConversionEngine(), request
        );
        conversion.convertir();

        assertEquals("SUCCESS", conversion.getStatut());
    }

    @Test
    void executer_delegueAConvertir() throws Exception {
        Path source = createTestImage(tempDir.resolve("test.png"), "png");

        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.JPG, tempDir
        ).build();

        Conversion conversion = new Conversion(
                "PNG", "JPG", new ImageIOConversionEngine(), request
        );
        conversion.executer();

        assertEquals("SUCCESS", conversion.getStatut());
    }

    @Test
    void annuler_changeStatut() {
        Conversion conversion = new Conversion("PNG", "JPG", null, null);
        conversion.annuler();
        assertEquals("ANNULE", conversion.getStatut());
    }

    @Test
    void heriteDeTraitement() {
        Conversion conversion = new Conversion("PNG", "JPG", null, null);
        assertTrue(conversion instanceof Traitement);
        assertNotNull(conversion.getDateDebut());
    }

    private Path createTestImage(Path path, String format) throws Exception {
        BufferedImage img = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, 50, 50);
        g.dispose();
        ImageIO.write(img, format, path.toFile());
        return path;
    }
}