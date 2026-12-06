package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.FileFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageIOConversionEngineTest {

    @TempDir
    Path tempDir;

    @Test
    void supports_accepteImages() {
        ImageIOConversionEngine engine = new ImageIOConversionEngine();
        assertTrue(engine.supports(FileFormat.PNG, FileFormat.JPG));
        assertTrue(engine.supports(FileFormat.JPG, FileFormat.PNG));
        assertTrue(engine.supports(FileFormat.WEBP, FileFormat.PNG));
        assertFalse(engine.supports(FileFormat.PNG, FileFormat.PDF));
        assertFalse(engine.supports(FileFormat.PDF, FileFormat.PNG));
        assertFalse(engine.supports(FileFormat.PNG, FileFormat.PNG));
    }

    @Test
    void convert_png_vers_jpg() throws Exception {
        Path source = createTestImage(tempDir.resolve("test.png"), "png");

        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.JPG, tempDir
        ).build();

        ImageIOConversionEngine engine = new ImageIOConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertTrue(Files.exists(result.outputPath()));
        assertTrue(result.outputPath().toString().endsWith(".jpg"));

        BufferedImage output = ImageIO.read(result.outputPath().toFile());
        assertNotNull(output);
    }

    @Test
    void convert_jpg_vers_png() throws Exception {
        Path source = createTestImage(tempDir.resolve("test.jpg"), "jpg");

        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.PNG, tempDir
        ).build();

        ImageIOConversionEngine engine = new ImageIOConversionEngine();
        ConversionResult result = engine.convert(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertTrue(Files.exists(result.outputPath()));
        assertTrue(result.outputPath().toString().endsWith(".png"));
    }

    private Path createTestImage(Path path, String format) throws Exception {
        BufferedImage img = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, 100, 100);
        g.dispose();
        ImageIO.write(img, format, path.toFile());
        return path;
    }
}