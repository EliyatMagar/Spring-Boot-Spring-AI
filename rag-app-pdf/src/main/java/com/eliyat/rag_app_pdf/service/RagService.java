package com.eliyat.rag_app_pdf.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public RagService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder){
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
    }

    //Step 1: Upload and process PDF
    public String uploadPdf(MultipartFile file) throws IOException {

        //Read PDF
        ByteArrayResource resource = new ByteArrayResource(file.getBytes()){
            @Override
            public String getFilename(){
                return file.getOriginalFilename();
            }
        };

        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource, PdfDocumentReaderConfig.builder()
                .withPagesPerDocument(1)
                .build());


        //Extract text from PDF
        List<Document> documents = pdfReader.read();

        if(documents.isEmpty()){
            throw new IllegalArgumentException(
                    "No readable content found in PDF"
            );
        }

        //Split text into smaller chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder().build();

        List<Document> chunks = splitter.apply(documents);

        //Store chunks and generate embeddings
        vectorStore.add(chunks);

        return "PDF uploaded successfully. Total chunks:" + chunks.size();

    }

    //Step 2: Ask questions using RAG
    public Map<String, String > chat(String question){
        //Retrieve relevant document chunks

        List<Document> similarDocuments =
                vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(question)
                                .topK(4)
                                .build()
                );

        if(similarDocuments.isEmpty()){
            return Map.of(
                    "question", question,
                    "answer", "I could not find relevant information in the upload documents"
            );
        }

        //Combine retrieved chunks
        String context = similarDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        //Send context + question to Ollama
        String answer = chatClient.prompt()
                .system("""
                        You are a helpful document assistant.
                        
                        Answer the user's question using ONLY
                        the provided document context.
                        
                        If the answer is not available in the context, say:
                        
                        "I could not find this information in the uploaded document."
                        
                        Do not make up information.
                        
                        Document Context:
                        """ + context)
                .user(question)
                .call()
                .content();

        return Map.of("question", question,
                "answer", answer);
    }
}

/*
    A. Reading PDF

        PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(
                resource, PdfDocumentReaderConfig.builder()
                                .withPagePerDocument(1)
                                .build()
         );

         This reads the uploaded PDF and extracts its text page by page.
         for example:

            Page 1:
            Hotel Name: ABC Hotel

            Check-in time: 2PM
            Check-out time: 12 pm

            Page 2:
            Single Room: $50
            Double Room: $80

            Page 3:
            Cancellation Policy:
            Customers can cancel 24 hours before arrival.

        Spring AI converts this content into Document objects.


    B. Splitting Documents

            TokenTextSplitter splitter = TokenTextSplitter.builder().build();

            List<Document> chunks = splitter.apply(documents);

        Why split?
            Imagine you upload a 100-page PDF. Sending the entire PDF to the LLM
            for every question would be inefficient.

            Instead, we divide the PDF into smaller chunks.
            For example:
                Original Pdf - 100 pages of information

                -pdf document
                - Chunk 1: Hotel details     Chunk 2: Room prices
                - Chunk 3: Check-in policy   Chunk 4: Cancellation
                - Chunk 5: Other details     Chunk 6: More chunks

                -> Generate embeddings and store(vector store)

        C. Generate embeddings

            vectorStore.add(chunks)

          This single line is very important.
          Spring AI automatically:
            1. Takes each document chunk
            2. Sends it to Ollama's embedding model
            3. Receives numerical vectors.
            4. Stores the vectors and their associated text.

          You don't need to manually call the embedding API.


       D. Retrieve relevant chunks

            List<Document> similarDocuments = vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(question)
                                .topK(4)
                                .build()
            )  ;

       Suppose the client asks:
            "What is the check-in-time?"
         The vector database searches for the four most relevant document chunks.

         It might return:
            -Chunk 1:
                Check-in time is 2PM
            -Chunk 2:
                Check-out time is 12PM
            -Chunk 3:
                The hotel reception operates 24 hours
            - Chunk 4:
                Guests should provide identification at check-in.

        The application sends these retrieved chunks to the LLM.

    E. Generate answer
        Sting answer = chatClient.prompt()
                        .system("Document context:" + context)
                        .user(question)
                        .call()
                        .content();

     This is where Ollama generates the final answer:
        The LLM receives both:
            - Context retrieved from the PDF.
            - The client's actual question


*  */
