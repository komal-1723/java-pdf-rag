package com.pdfqa.model;

import java.util.Arrays;

public class Chunk {

    private final long id;
    private final String documentName;
    private final int pageNumber;
    private final String text;
    private final float[] embedding;

    public Chunk(
            long id,
            String documentName,
            int pageNumber,
            String text,
            float[] embedding) {

        this.id = id;
        this.documentName = documentName;
        this.pageNumber = pageNumber;
        this.text = text;
        this.embedding = embedding;
    }

    public long getId() {
        return id;
    }

    public String getDocumentName() {
        return documentName;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public String getText() {
        return text;
    }

    public float[] getEmbedding() {
        return embedding;
    }

    @Override
    public String toString() {
        return "Chunk{" +
                "id=" + id +
                ", documentName='" + documentName + '\'' +
                ", pageNumber=" + pageNumber +
                ", text='" + text + '\'' +
                ", embedding=" + Arrays.toString(embedding) +
                '}';
    }
}