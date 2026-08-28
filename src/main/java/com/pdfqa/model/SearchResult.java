package com.pdfqa.model;

public class SearchResult {

    private final Chunk chunk;
    private final double similarityScore;

    public SearchResult(Chunk chunk, double similarityScore) {
        this.chunk = chunk;
        this.similarityScore = similarityScore;
    }

    public Chunk getChunk() {
        return chunk;
    }

    public double getSimilarityScore() {
        return similarityScore;
    }

    @Override
    public String toString() {
        return "SearchResult{" +
                "chunk=" + chunk +
                ", similarityScore=" + similarityScore +
                '}';
    }
}