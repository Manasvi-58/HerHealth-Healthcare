package com.core2web.config;

import io.github.cdimascio.dotenv.Dotenv;

/** Loads local configuration without embedding credentials in source code. */
public final class AppConfig {
    private static final Dotenv DOTENV = Dotenv.configure()
            .directory(System.getProperty("user.dir"))
            .ignoreIfMissing()
            .ignoreIfMalformed()
            .load();

    private AppConfig() {
    }

    public static String get(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = DOTENV.get(key);
        }
        return value == null ? "" : value.trim();
    }
}
