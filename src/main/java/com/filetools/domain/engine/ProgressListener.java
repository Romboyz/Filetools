package com.filetools.domain.engine;

@FunctionalInterface
public interface ProgressListener {

    /**
     * @param progress valeur entre 0.0 et 1.0
     * @param message  description lisible
     */
    void onProgress(double progress, String message);

    ProgressListener NONE = (p, m) -> { };
}