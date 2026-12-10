package com.example.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RAGPdfDataLoader {

    private final VectorStore vectorStore;

    @Value("classpath:employee_handbook_rag_demo.pdf")
    Resource pdfResource;

    public RAGPdfDataLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void loadPdfDataToVectorStore() {

        // read data from database
        // create one customer support DB (question-answer)

        TikaDocumentReader documentReader = new TikaDocumentReader(pdfResource);
        List<Document> documents = documentReader.get();

        // split the document into chunks of 20 tokens each, with a maximum of 200 chunks
        TextSplitter textSplitter = TokenTextSplitter.builder()
                .withChunkSize(20)
                .withMaxNumChunks(200)
                .build();

        // split the documents into chunks
        List<Document> documentChunks = textSplitter.split(documents);

        vectorStore.add(documentChunks);
    }

// 100 lines content in my file
// 20 token -> 5 chunks
//10 token -> 10 chunks - semantic search -
}
