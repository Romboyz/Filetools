package com.filetools.infra.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibreOfficeLocatorTest {

    @Test
    void find_neLevePasDException() {
        LibreOfficeLocator locator = new LibreOfficeLocator();
        assertDoesNotThrow(locator::find);
        assertDoesNotThrow(locator::isAvailable);
    }
}