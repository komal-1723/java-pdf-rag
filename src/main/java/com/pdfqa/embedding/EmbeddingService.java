package com.pdfqa.embedding;

public interface EmbeddingService {

    float[] generateEmbedding(String text) throws Exception;
}