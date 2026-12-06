package com.filetools.domain.pdf;

import com.filetools.domain.engine.ConversionException;
import java.nio.file.Path;
import java.util.List;

public interface DocumentOperationsEngine {
    Path mergePdfs(List<Path> sources, Path destination) throws ConversionException;
    List<Path> splitPdf(Path source, Path destinationDir) throws ConversionException;
    Path extractPages(Path source, int startPage, int endPage, Path destination) throws ConversionException;
    int getPageCount(Path source) throws ConversionException;
    Path compressPdf(Path source, Path destination) throws ConversionException;
    Path protectPdf(Path source, Path destination, String password) throws ConversionException;
    Path concatTexts(List<Path> sources, Path destination) throws ConversionException;

    // NOUVELLES MÉTHODES
    Path extractSpecificPages(Path source, List<Integer> pageNumbers, Path destination) throws ConversionException;
    List<Path> splitSpecificPages(Path source, List<Integer> pageNumbers, Path destinationDir) throws ConversionException;
}