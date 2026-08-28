package com.pdfqa.chunking;

import java.util.ArrayList;
import java.util.List;

import com.pdfqa.config.Config;

public class TextChunker {

    private final int chunkSize;
    private final int chunkOverlap;

    public TextChunker() {
        this.chunkSize = Config.CHUNK_SIZE;
        this.chunkOverlap = Config.CHUNK_OVERLAP;

        validateConfiguration();
    }

    public TextChunker(int chunkSize, int chunkOverlap) {
        this.chunkSize = chunkSize;
        this.chunkOverlap = chunkOverlap;

        validateConfiguration();
    }

    public List<String> splitText(String text) {

        if (text == null || text.isBlank()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();

        int textLength = text.length();
        int start = 0;

        while (start < textLength) {

            int end = Math.min(start + chunkSize, textLength);

            String chunk = text.substring(start, end).trim();

            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end >= textLength) {
                break;
            }

            start = end - chunkOverlap;
        }

        return chunks;
    }

    private void validateConfiguration() {

        if (chunkSize <= 0) {
            throw new IllegalArgumentException(
                    "Chunk size must be greater than zero."
            );
        }

        if (chunkOverlap < 0) {
            throw new IllegalArgumentException(
                    "Chunk overlap cannot be negative."
            );
        }

        if (chunkOverlap >= chunkSize) {
            throw new IllegalArgumentException(
                    "Chunk overlap must be smaller than chunk size."
            );
        }
    }

    public int getChunkSize() {
        return chunkSize;
    }

    public int getChunkOverlap() {
        return chunkOverlap;
    }
}