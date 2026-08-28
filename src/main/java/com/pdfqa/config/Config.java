package com.pdfqa.config;

public final class Config {

    private Config() {
        // Prevent object creation.
    }

    // ============================================================
    // PostgreSQL Configuration
    // ============================================================

    public static final String DB_URL =
            getEnv(
                    "DB_URL",
                    "jdbc:postgresql://localhost:5432/pdf_rag"
            );

    public static final String DB_USER =
            getEnv("DB_USER", "postgres");

    public static final String DB_PASSWORD =
            getEnv("DB_PASSWORD", "postgres");


    // ============================================================
    // Ollama Embedding Configuration
    // ============================================================

    public static final String EMBEDDING_API_URL =
            getEnv(
                    "EMBEDDING_API_URL",
                    "http://localhost:11434/api/embeddings"
            );

    public static final String EMBEDDING_API_KEY = "";

    public static final String EMBEDDING_MODEL =
            getEnv(
                    "EMBEDDING_MODEL",
                    "nomic-embed-text"
            );


    // ============================================================
    // Ollama LLM Configuration
    // ============================================================

    public static final String LLM_API_URL =
            getEnv(
                    "LLM_API_URL",
                    "http://localhost:11434/api/chat"
            );

    public static final String LLM_API_KEY = "";

    public static final String LLM_MODEL =
            getEnv(
                    "LLM_MODEL",
                    "llama3:latest"
            );


    // ============================================================
    // RAG Configuration
    // ============================================================

    public static final int CHUNK_SIZE =
            getIntEnv("CHUNK_SIZE", 1000);

    public static final int CHUNK_OVERLAP =
            getIntEnv("CHUNK_OVERLAP", 200);

    public static final int TOP_K =
            getIntEnv("TOP_K", 3);


    // ============================================================
    // PDF Configuration
    // ============================================================

    public static final String PDF_DIRECTORY =
            getEnv(
                    "PDF_DIRECTORY",
                    "data/pdfs"
            );


    // ============================================================
    // Helper Methods
    // ============================================================

    private static String getEnv(
            String name,
            String defaultValue) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return value;
    }


    private static int getIntEnv(
            String name,
            int defaultValue) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value);

        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }
}