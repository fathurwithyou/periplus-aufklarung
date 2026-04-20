package com.periplus.qa.driver;

import java.util.Locale;

public enum BrowserType {
    CHROME,
    FIREFOX,
    EDGE;

    public static BrowserType from(String raw) {
        if (raw == null || raw.isBlank()) {
            return CHROME;
        }
        try {
            return BrowserType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Unsupported browser '" + raw + "'. Use one of: chrome, firefox, edge.");
        }
    }
}
