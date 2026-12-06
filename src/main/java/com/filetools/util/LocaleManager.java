package com.filetools.util;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Force la locale française et centralise l'accès aux messages.
 */
public final class LocaleManager {

    private static ResourceBundle bundle;

    private LocaleManager() {
    }

    public static void initialize() {
        Locale.setDefault(Locale.FRANCE);
        bundle = ResourceBundle.getBundle("i18n.messages", Locale.FRANCE);
    }

    public static String getString(String key) {
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return "!" + key + "!";
        }
    }
}