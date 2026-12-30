package com.eliyat.rag_app_pdf.config;

import org.springframework.ai.embedding.EmbeddingModel;

import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RagConfig {

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel){
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
/*
*  What happens here?
*   Spring AI automatically creates an EmbeddingModal using Ollama
*   We inject that modal into SimpleVectorStore
*   Whenever we add a document, Spring AI generates embeddings.
*   The vector store stores the document chunks and their embeddings
*
* For this learning project , an in-memory vector store is sufficient. Its contents disappear when the application restarts.
* later , we can replace it with PostgreSQL + PGVector or another persistent vector database.
*
* */