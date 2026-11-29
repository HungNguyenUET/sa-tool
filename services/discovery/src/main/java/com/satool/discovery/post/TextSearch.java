package com.satool.discovery.post;

/** PostgreSQL text search configuration per locale (ADR-0004). Vietnamese has no built-in stemmer. */
final class TextSearch {

    private TextSearch() {
    }

    static String configFor(String locale) {
        return switch (locale) {
            case "en" -> "english";
            default -> "simple";
        };
    }
}
