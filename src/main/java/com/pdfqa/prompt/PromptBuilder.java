package com.pdfqa.prompt;

import java.util.List;

import com.pdfqa.model.SearchResult;

public class PromptBuilder {

    private static final String SYSTEM_INSTRUCTION = """
            You are a document question-answering assistant.

            Answer the user's question using only the provided document context.

            If the answer cannot be found in the provided context,
            clearly state that the answer was not found in the documents.

            Do not invent information.
            """;

    public String buildPrompt(
            String question,
            List<SearchResult> searchResults) {

        validateInput(question, searchResults);

        StringBuilder context = new StringBuilder();

        for (SearchResult result : searchResults) {

            if (result == null || result.getChunk() == null) {
                continue;
            }

            context.append("Document: ")
                    .append(result.getChunk().getDocumentName())
                    .append("\n");

            context.append("Page: ")
                    .append(result.getChunk().getPageNumber())
                    .append("\n");

            context.append("Similarity: ")
                    .append(result.getSimilarityScore())
                    .append("\n");

            context.append("Content:\n")
                    .append(result.getChunk().getText())
                    .append("\n\n");
        }

        return SYSTEM_INSTRUCTION
                + "\n\n"
                + "DOCUMENT CONTEXT:\n"
                + context
                + "\n"
                + "USER QUESTION:\n"
                + question.trim();
    }

    private void validateInput(
            String question,
            List<SearchResult> searchResults) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be null or empty."
            );
        }

        if (searchResults == null) {
            throw new IllegalArgumentException(
                    "Search results cannot be null."
            );
        }
    }
}