package com.sms.automation.utils;

import java.text.Normalizer;

/**
 * Small text helper to make assertions resilient to Vietnamese diacritics.
 */
public class TextUtils {

    /**
     * Normalize a string to:
     * - NFD form
     * - remove diacritics
     * - lowercase
     */
    public static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        n = n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return n.toLowerCase();
    }
}
