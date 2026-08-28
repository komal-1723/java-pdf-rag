package com.pdfqa.model;

public class PageContent {

    private final int pageNumber;
    private final String text;

    public PageContent(int pageNumber, String text) {
        this.pageNumber = pageNumber;
        this.text = text;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public String getText() {
        return text;
    }
}