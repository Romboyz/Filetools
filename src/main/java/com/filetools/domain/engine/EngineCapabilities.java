package com.filetools.domain.engine;

import java.util.List;

/**
 * Décrit les limitations connues d'un moteur.
 */
public final class EngineCapabilities {

    private final String name;
    private final boolean preservesLayout;
    private final List<String> limitations;

    public EngineCapabilities(String name, boolean preservesLayout, List<String> limitations) {
        this.name = name;
        this.preservesLayout = preservesLayout;
        this.limitations = List.copyOf(limitations);
    }

    public String name() { return name; }
    public boolean preservesLayout() { return preservesLayout; }
    public List<String> limitations() { return limitations; }
}