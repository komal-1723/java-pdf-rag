package com.pdfqa.reader;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import com.pdfqa.model.Document;
import com.pdfqa.model.PageContent;

public class PdfReader implements DocumentReader {

    @Override
    public List<PageContent> extractPages(
            Document document) throws IOException {

        File pdfFile =
                new File(document.getFilePath());

        if (!pdfFile.exists()) {
            throw new IOException(
                    "PDF file not found: "
                            + document.getFilePath()
            );
        }

        if (!pdfFile.isFile()) {
            throw new IOException(
                    "The specified path is not a file: "
                            + document.getFilePath()
            );
        }

        try (PDDocument pdfDocument =
                     Loader.loadPDF(pdfFile)) {

            if (pdfDocument.isEncrypted()) {
                throw new IOException(
                        "Encrypted PDFs are not supported."
                );
            }

            PDFTextStripper textStripper =
                    new PDFTextStripper();

            List<PageContent> pages =
                    new ArrayList<>();

            for (int pageNumber = 1;
                 pageNumber <= pdfDocument.getNumberOfPages();
                 pageNumber++) {

                textStripper.setStartPage(pageNumber);
                textStripper.setEndPage(pageNumber);

                String pageText =
                        textStripper
                                .getText(pdfDocument)
                                .trim();

                if (!pageText.isEmpty()) {

                    pages.add(
                            new PageContent(
                                    pageNumber,
                                    pageText
                            )
                    );
                }
            }

            return pages;
        }
    }
}