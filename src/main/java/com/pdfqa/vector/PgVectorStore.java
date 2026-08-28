package com.pdfqa.vector;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pdfqa.config.Config;
import com.pdfqa.model.Chunk;
import com.pdfqa.model.SearchResult;
import com.pgvector.PGvector;

public class PgVectorStore implements VectorStore {

    private static final String INSERT_CHUNK_SQL = """
            INSERT INTO document_chunks
                (document_name, page_number, chunk_text, embedding)
            VALUES
                (?, ?, ?, ?)
            """;

    private static final String SEARCH_SIMILAR_SQL = """
            SELECT
                id,
                document_name,
                page_number,
                chunk_text,
                embedding,
                embedding <=> ? AS distance
            FROM document_chunks
            ORDER BY embedding <=> ?
            LIMIT ?
            """;

    @Override
    public void saveChunk(Chunk chunk) throws SQLException {

        if (chunk == null) {
            throw new IllegalArgumentException(
                    "Chunk cannot be null."
            );
        }

        if (chunk.getEmbedding() == null
                || chunk.getEmbedding().length == 0) {

            throw new IllegalArgumentException(
                    "Chunk embedding cannot be empty."
            );
        }

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             INSERT_CHUNK_SQL)) {

            statement.setString(
                    1,
                    chunk.getDocumentName()
            );

            statement.setInt(
                    2,
                    chunk.getPageNumber()
            );

            statement.setString(
                    3,
                    chunk.getText()
            );

            statement.setObject(
                    4,
                    new PGvector(chunk.getEmbedding())
            );

            statement.executeUpdate();
        }
    }

    @Override
    public List<SearchResult> searchSimilar(
            float[] queryEmbedding,
            int topK
    ) throws SQLException {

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

        List<SearchResult> results =
                new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             SEARCH_SIMILAR_SQL)) {

            PGvector queryVector =
                    new PGvector(queryEmbedding);

            statement.setObject(
                    1,
                    queryVector
            );

            statement.setObject(
                    2,
                    queryVector
            );

            statement.setInt(
                    3,
                    topK
            );

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    long id =
                            resultSet.getLong("id");

                    String documentName =
                            resultSet.getString(
                                    "document_name"
                            );

                    int pageNumber =
                            resultSet.getInt(
                                    "page_number"
                            );

                    String text =
                            resultSet.getString(
                                    "chunk_text"
                            );

                    double distance =
                            resultSet.getDouble(
                                    "distance"
                            );

                    String embeddingText =
                            resultSet.getString(
                                    "embedding"
                            );

                    PGvector storedEmbedding =
                            new PGvector(
                                    embeddingText
                            );

                    float[] embedding =
                            storedEmbedding.toArray();

                    Chunk chunk =
                            new Chunk(
                                    id,
                                    documentName,
                                    pageNumber,
                                    text,
                                    embedding
                            );

                    double similarityScore =
                            1.0 - distance;

                    results.add(
                            new SearchResult(
                                    chunk,
                                    similarityScore
                            )
                    );
                }
            }
        }

        return results;
    }

    private Connection getConnection()
            throws SQLException {

        Connection connection =
                DriverManager.getConnection(
                        Config.DB_URL,
                        Config.DB_USER,
                        Config.DB_PASSWORD
                );

        connection.createStatement().execute(
                "CREATE EXTENSION IF NOT EXISTS vector"
        );

        return connection;
    }
}