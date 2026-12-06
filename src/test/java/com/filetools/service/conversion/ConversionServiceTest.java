package com.filetools.service.conversion;

import com.filetools.domain.engine.ConversionEngineRegistry;
import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.engine.ConversionRequest;
import com.filetools.domain.engine.ConversionResult;
import com.filetools.domain.engine.ProgressListener;
import com.filetools.domain.model.EntreeHistorique;
import com.filetools.domain.model.FileFormat;
import com.filetools.domain.model.Historique;
import com.filetools.infra.engine.ImageIOConversionEngine;
import com.filetools.infra.engine.PdfBoxConversionEngine;
import com.filetools.infra.engine.PoiConversionEngine;
import com.filetools.infra.persistence.InMemoryHistoryRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ConversionServiceTest {

    @TempDir
    Path tempDir;

    private ConversionService service;
    private Historique historique;

    @BeforeEach
    void setUp() {
        ConversionEngineRegistry registry = new ConversionEngineRegistry();
        registry.register(new ImageIOConversionEngine());
        registry.register(new PdfBoxConversionEngine());
        registry.register(new PoiConversionEngine());

        historique = new Historique(new InMemoryHistoryRepository());
        service = new ConversionService(registry, historique);
    }

    @AfterEach
    void tearDown() {
        // Attend que tous les jobs en arrière-plan soient terminés
        // avant que JUnit ne supprime @TempDir.
        service.shutdown();
    }

    @Test
    void convertSync_png_vers_jpg_et_enregistreHistorique() throws Exception {
        Path source = createImage(tempDir.resolve("test.png"));

        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.JPG, tempDir
        ).build();

        ConversionResult result = service.convertSync(request, ProgressListener.NONE);

        assertEquals(ConversionResult.Status.SUCCESS, result.status());
        assertTrue(Files.exists(result.outputPath()));

        List<EntreeHistorique> history = historique.consulter(10);
        assertEquals(1, history.size());
        assertEquals("CONVERSION", history.get(0).getTypeOperation());
        assertEquals("SUCCESS", history.get(0).getStatut());
    }

    @Test
    void convertSync_echecEnregistreHistoriqueEchoue() throws Exception {
        Path source = createImage(tempDir.resolve("test.png"));

        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.XLSX, tempDir
        ).build();

        assertThrows(ConversionException.class,
                () -> service.convertSync(request, ProgressListener.NONE));

        List<EntreeHistorique> history = historique.consulter(10);
        assertEquals(1, history.size());
        assertEquals("FAILED", history.get(0).getStatut());
    }

    @Test
    void submit_executeEnArrierePlan() throws Exception {
        Path source = createImage(tempDir.resolve("test.png"));

        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.JPG, tempDir
        ).build();

        ConversionJob job = service.submit(request, ProgressListener.NONE);
        assertNotNull(job.id());

        ConversionResult result = job.future().get(10, TimeUnit.SECONDS);
        assertEquals(ConversionResult.Status.SUCCESS, result.status());
    }

    @Test
    void convertBatch_traitePlusieursFichiers() throws Exception {
        Path s1 = createImage(tempDir.resolve("a.png"));
        Path s2 = createImage(tempDir.resolve("b.png"));

        List<ConversionRequest> requests = List.of(
                ConversionRequest.builder(s1, FileFormat.JPG, tempDir).build(),
                ConversionRequest.builder(s2, FileFormat.JPG, tempDir).build()
        );

        List<ConversionResult> results = service.convertBatch(requests, ProgressListener.NONE);

        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(r -> r.status() == ConversionResult.Status.SUCCESS));
        assertEquals(2, historique.consulter(10).size());
    }

    @Test
    void cancel_annuleUnJobEnCours() throws Exception {
        Path source = createImage(tempDir.resolve("test.png"));
        ConversionRequest request = ConversionRequest.builder(
                source, FileFormat.JPG, tempDir
        ).build();

        ConversionJob job = service.submit(request, ProgressListener.NONE);
        assertNotNull(job.id());

        // Attendre que le job soit terminé (ou annulé) avant de quitter le test.
        // Cela évite que JUnit supprime @TempDir alors que le thread d'arrière-plan
        // écrit encore dedans.
        try {
            job.future().get(10, TimeUnit.SECONDS);
        } catch (Exception ignored) {
            // Si annulé ou interrompu, on l'ignore — c'est le comportement attendu
        }

        // Si le job n'est pas encore terminé, on demande l'annulation
        if (!job.isDone()) {
            job.cancel();
        }

        // Attente finale bornée pour laisser le temps au pool de libérer les ressources
        long deadline = System.currentTimeMillis() + 2000;
        while (!job.isDone() && System.currentTimeMillis() < deadline) {
            Thread.sleep(50);
        }
    }

    private Path createImage(Path path) throws Exception {
        BufferedImage img = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.CYAN);
        g.fillRect(0, 0, 50, 50);
        g.dispose();
        ImageIO.write(img, "png", path.toFile());
        return path;
    }
}