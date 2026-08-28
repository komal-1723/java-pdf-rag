package com.pdfqa;

import com.pdfqa.chunking.TextChunker;
import com.pdfqa.embedding.EmbeddingApiClient;
import com.pdfqa.embedding.EmbeddingService;
import com.pdfqa.llm.LLMApiClient;
import com.pdfqa.llm.LLMService;
import com.pdfqa.prompt.PromptBuilder;
import com.pdfqa.reader.DocumentReader;
import com.pdfqa.reader.PdfReader;
import com.pdfqa.retrieval.Retriever;
import com.pdfqa.service.RAGService;
import com.pdfqa.ui.RAGApplication;
import com.pdfqa.vector.PgVectorStore;
import com.pdfqa.vector.VectorStore;

public class Main {

    public static void main(String[] args) {

        try {

            System.out.println("=================================");
            System.out.println("       Java PDF RAG System");
            System.out.println("=================================");

            // ----------------------------------------------------
            // Create RAG components
            // ----------------------------------------------------

            DocumentReader documentReader =
                    new PdfReader();

            TextChunker textChunker =
                    new TextChunker();

            EmbeddingService embeddingService =
                    new EmbeddingApiClient();

            VectorStore vectorStore =
                    new PgVectorStore();

            Retriever retriever =
                    new Retriever(vectorStore);

            PromptBuilder promptBuilder =
                    new PromptBuilder();

            LLMService llmService =
                    new LLMApiClient();

            // ----------------------------------------------------
            // Create RAG service
            // ----------------------------------------------------

            RAGService ragService =
                    new RAGService(
                            documentReader,
                            textChunker,
                            embeddingService,
                            vectorStore,
                            retriever,
                            promptBuilder,
                            llmService
                    );

            System.out.println();
            System.out.println(
                    "RAG components initialized."
            );

            // ----------------------------------------------------
            // Launch Swing application
            // ----------------------------------------------------

            RAGApplication.launch(ragService);

        } catch (Exception exception) {

            System.err.println();
            System.err.println(
                    "Application failed."
            );

            System.err.println(
                    "Reason: "
                            + exception.getMessage()
            );

            exception.printStackTrace();
        }
    }
}