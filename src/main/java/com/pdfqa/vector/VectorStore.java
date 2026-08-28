package com.pdfqa.vector;

import java.util.List;

import com.pdfqa.model.Chunk;
import com.pdfqa.model.SearchResult;

public interface VectorStore {

    void saveChunk(Chunk chunk) throws Exception;

    List<SearchResult> searchSimilar(
            float[] queryEmbedding,
            int topK
    ) throws Exception;
}