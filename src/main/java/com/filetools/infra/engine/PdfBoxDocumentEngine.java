package com.filetools.infra.engine;

import com.filetools.domain.engine.ConversionException;
import com.filetools.domain.pdf.DocumentOperationsEngine;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.pdfbox.multipdf.Splitter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PdfBoxDocumentEngine implements DocumentOperationsEngine {

    private static final Logger LOG = LoggerFactory.getLogger(PdfBoxDocumentEngine.class);

    @Override
    public Path mergePdfs(List<Path> sources, Path destination) throws ConversionException {
        try {
            PDFMergerUtility merger = new PDFMergerUtility();
            for (Path source : sources) merger.addSource(source.toFile());
            merger.setDestinationFileName(destination.toString());
            merger.mergeDocuments(null);
            return destination;
        } catch (Exception e) {
            throw new ConversionException("Échec de la fusion PDF", e);
        }
    }

    @Override
    public List<Path> splitPdf(Path source, Path destinationDir) throws ConversionException {
        List<Path> outputs = new ArrayList<>();
        try (PDDocument document = PDDocument.load(source.toFile())) {
            Splitter splitter = new Splitter();
            List<PDDocument> pages = splitter.split(document);
            String baseName = stripExtension(source.getFileName().toString());
            Files.createDirectories(destinationDir);
            for (int i = 0; i < pages.size(); i++) {
                try (PDDocument pageDoc = pages.get(i)) {
                    Path out = destinationDir.resolve(baseName + "_page" + (i + 1) + ".pdf");
                    pageDoc.save(out.toFile());
                    outputs.add(out);
                }
            }
            return outputs;
        } catch (Exception e) {
            throw new ConversionException("Échec de la division PDF", e);
        }
    }

    @Override
    public Path extractPages(Path source, int startPage, int endPage, Path destination) throws ConversionException {
        try (PDDocument document = PDDocument.load(source.toFile())) {
            if (startPage < 1 || endPage > document.getNumberOfPages() || startPage > endPage) {
                throw new ConversionException("Plage de pages invalide");
            }
            PDDocument extracted = new PDDocument();
            for (int i = startPage - 1; i < endPage; i++) {
                extracted.addPage(document.getPage(i));
            }
            extracted.save(destination.toFile());
            extracted.close();
            return destination;
        } catch (Exception e) {
            throw new ConversionException("Échec de l'extraction PDF", e);
        }
    }

    // NOUVELLE MÉTHODE : Extraire des pages spécifiques dans un seul fichier
    @Override
    public Path extractSpecificPages(Path source, List<Integer> pageNumbers, Path destination) throws ConversionException {
        try (PDDocument document = PDDocument.load(source.toFile())) {
            PDDocument extracted = new PDDocument();
            for (int pageNum : pageNumbers) {
                if (pageNum < 1 || pageNum > document.getNumberOfPages()) {
                    throw new ConversionException("Page " + pageNum + " invalide (total: " + document.getNumberOfPages() + ")");
                }
                extracted.addPage(document.getPage(pageNum - 1));
            }
            extracted.save(destination.toFile());
            extracted.close();
            return destination;
        } catch (Exception e) {
            throw new ConversionException("Échec de l'extraction des pages spécifiques", e);
        }
    }

    // NOUVELLE MÉTHODE : Diviser en créant un fichier par page spécifique
    @Override
    public List<Path> splitSpecificPages(Path source, List<Integer> pageNumbers, Path destinationDir) throws ConversionException {
        List<Path> outputs = new ArrayList<>();
        try (PDDocument document = PDDocument.load(source.toFile())) {
            String baseName = stripExtension(source.getFileName().toString());
            Files.createDirectories(destinationDir);
            for (int pageNum : pageNumbers) {
                if (pageNum < 1 || pageNum > document.getNumberOfPages()) {
                    throw new ConversionException("Page " + pageNum + " invalide");
                }
                PDDocument singlePage = new PDDocument();
                singlePage.addPage(document.getPage(pageNum - 1));
                Path out = destinationDir.resolve(baseName + "_page" + pageNum + ".pdf");
                singlePage.save(out.toFile());
                singlePage.close();
                outputs.add(out);
            }
            return outputs;
        } catch (Exception e) {
            throw new ConversionException("Échec de la division par pages spécifiques", e);
        }
    }

    @Override
    public int getPageCount(Path source) throws ConversionException {
        try (PDDocument document = PDDocument.load(source.toFile())) {
            return document.getNumberOfPages();
        } catch (Exception e) {
            throw new ConversionException("Impossible de lire le PDF", e);
        }
    }

    @Override
    public Path compressPdf(Path source, Path destination) throws ConversionException {
        try (PDDocument document = PDDocument.load(source.toFile())) {
            document.setDocumentInformation(new org.apache.pdfbox.pdmodel.PDDocumentInformation());
            document.save(destination.toFile());
            return destination;
        } catch (Exception e) {
            throw new ConversionException("Échec de la compression PDF", e);
        }
    }

    @Override
    public Path protectPdf(Path source, Path destination, String password) throws ConversionException {
        try (PDDocument document = PDDocument.load(source.toFile())) {
            AccessPermission ap = new AccessPermission();
            StandardProtectionPolicy policy = new StandardProtectionPolicy("owner_" + password, password, ap);
            policy.setEncryptionKeyLength(256);
            document.protect(policy);
            document.save(destination.toFile());
            return destination;
        } catch (Exception e) {
            throw new ConversionException("Échec de la protection PDF", e);
        }
    }

    @Override
    public Path concatTexts(List<Path> sources, Path destination) throws ConversionException {
        try {
            StringBuilder sb = new StringBuilder();
            for (Path source : sources) {
                sb.append(Files.readString(source, StandardCharsets.UTF_8));
                sb.append("\n\n---\n\n");
            }
            Files.writeString(destination, sb.toString(), StandardCharsets.UTF_8);
            return destination;
        } catch (Exception e) {
            throw new ConversionException("Échec de la concaténation", e);
        }
    }

    private String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}