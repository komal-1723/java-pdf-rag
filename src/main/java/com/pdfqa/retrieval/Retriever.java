package com.pdfqa.retrieval;

import java.util.List;

import com.pdfqa.model.SearchResult;
import com.pdfqa.vector.VectorStore;

public class Retriever {

    private final VectorStore vectorStore;

    public Retriever(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<SearchResult> retrieve(
            float[] queryEmbedding,
            int topK) throws Exception {

        if (queryEmbedding == null
                || queryEmbedding.length == 0) {

            throw new IllegalArgumentException(
                    "Query embedding cannot be empty."
            );
        }

        if (topK <= 0) {
            throw new IllegalArgumentException(
                    "topK must be greater than zero."
            );
        }

        return vectorStore.searchSimilar(
                queryEmbedding,
                topK
        );
    }
}