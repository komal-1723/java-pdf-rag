package com.pdfqa.reader;

import java.util.List;

import com.pdfqa.model.Document;
import com.pdfqa.model.PageContent;

public interface DocumentReader {

    List<PageContent> extractPages(Document document)
            throws Exception;
}