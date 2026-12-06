package com.filetools.ui;

import javafx.scene.paint.Color;

/**
 * Design tokens partagés par l'UI.
 * Reprend variables.css du design HTML de référence.
 */
public final class Theme {

    private Theme() {}

    public static final Color PRIMARY        = Color.web("#4f46e5");
    public static final Color PRIMARY_HOVER  = Color.web("#4338ca");
    public static final Color PRIMARY_SOFT   = Color.web("#eef2ff");
    public static final Color TEXT           = Color.web("#0f172a");
    public static final Color TEXT_MUTED     = Color.web("#64748b");
    public static final Color BG             = Color.web("#f8fafc");
    public static final Color SURFACE        = Color.web("#ffffff");
    public static final Color BORDER         = Color.web("#e2e8f0");
    public static final Color SUCCESS        = Color.web("#10b981");
    public static final Color DANGER         = Color.web("#ef4444");

    public static final String FONT_FAMILY = "Segoe UI";
    public static final int FONT_SMALL = 12;
    public static final int FONT_NORMAL = 14;
    public static final int FONT_LARGE = 18;
    public static final int FONT_TITLE = 24;
}