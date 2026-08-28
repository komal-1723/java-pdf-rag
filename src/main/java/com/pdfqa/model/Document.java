package com.pdfqa.model;

public class Document {

    private final String documentName;
    private final String filePath;

    public Document(String documentName, String filePath) {
        this.documentName = documentName;
        this.filePath = filePath;
    }

    public String getDocumentName() {
        return documentName;
    }

    public String getFilePath() {
        return filePath;
    }

    @Override
    public String toString() {
        return "Document{" +
                "documentName='" + documentName + '\'' +
                ", filePath='" + filePath + '\'' +
                '}';
    }
}