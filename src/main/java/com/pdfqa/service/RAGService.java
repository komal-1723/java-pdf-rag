package com.pdfqa.service;

import java.util.List;

import com.pdfqa.chunking.TextChunker;
import com.pdfqa.embedding.EmbeddingService;
import com.pdfqa.llm.LLMService;
import com.pdfqa.model.Chunk;
import com.pdfqa.model.Document;
import com.pdfqa.model.PageContent;
import com.pdfqa.model.SearchResult;
import com.pdfqa.prompt.PromptBuilder;
import com.pdfqa.reader.DocumentReader;
import com.pdfqa.retrieval.Retriever;
import com.pdfqa.vector.VectorStore;

public class RAGService {

    private final DocumentReader documentReader;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private final VectorStore vectorStore;
    private final Retriever retriever;
    private final PromptBuilder promptBuilder;
    private final LLMService llmService;

    public RAGService(
            DocumentReader documentReader,
            TextChunker textChunker,
            EmbeddingService embeddingService,
            VectorStore vectorStore,
            Retriever retriever,
            PromptBuilder promptBuilder,
            LLMService llmService) {

        this.documentReader = documentReader;
        this.textChunker = textChunker;
        this.embeddingService = embeddingService;
        this.vectorStore = vectorStore;
        this.retriever = retriever;
        this.promptBuilder = promptBuilder;
        this.llmService = llmService;
    }

    public void indexDocument(Document document) throws Exception {

        if (document == null) {
            throw new IllegalArgumentException(
                    "Document cannot be null."
            );
        }

        List<PageContent> pages =
                documentReader.extractPages(document);

        if (pages == null || pages.isEmpty()) {
            throw new IllegalArgumentException(
                    "No text could be extracted from the document: "
                            + document.getDocumentName()
            );
        }

        long chunkId = 1;

        for (PageContent page : pages) {

            if (page == null
                    || page.getText() == null
                    || page.getText().isBlank()) {
                continue;
            }

            List<String> textChunks =
                    textChunker.splitText(
                            page.getText()
                    );

            for (String text : textChunks) {

                if (text == null || text.isBlank()) {
                    continue;
                }

                float[] embedding =
                        embeddingService.generateEmbedding(text);

                Chunk chunk = new Chunk(
                        chunkId++,
                        document.getDocumentName(),
                        page.getPageNumber(),
                        text,
                        embedding
                );

                vectorStore.saveChunk(chunk);
            }
        }

        if (chunkId == 1) {
            throw new IllegalArgumentException(
                    "No chunks were created from the document: "
                            + document.getDocumentName()
            );
        }
    }

    public String askQuestion(
            String question,
            int topK) throws Exception {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be null or empty."
            );
        }

        if (topK <= 0) {
            throw new IllegalArgumentException(
                    "topK must be greater than zero."
            );
        }

        float[] questionEmbedding =
                embeddingService.generateEmbedding(question);

        List<SearchResult> searchResults =
                retriever.retrieve(
                        questionEmbedding,
                        topK
                );

        if (searchResults == null
                || searchResults.isEmpty()) {

            return "No relevant information was found in the documents.";
        }

        String prompt =
                promptBuilder.buildPrompt(
                        question,
                        searchResults
                );

        return llmService.generateAnswer(prompt);
    }
} 