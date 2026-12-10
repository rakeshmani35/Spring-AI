package com.example.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.postretrieval.document.DocumentPostProcessor;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public class SimpleFilteringPostProcessor implements DocumentPostProcessor {

    @Override
    public List<Document> process(Query query, List<Document> documents) {
        System.out.println("Applying SimpleFilteringPostProcessor to filter documents based on the query.... ");
        return documents.stream()
                .filter(doc -> doc.getText().contains("Company overview"))
                .toList();
    }

    @Override
    public List<Document> apply(Query query, List<Document> documents) {
        return DocumentPostProcessor.super.apply(query, documents);
    }

    @Override
    public <V> BiFunction<Query, List<Document>, V> andThen(Function<? super List<Document>, ? extends V> after) {
        return DocumentPostProcessor.super.andThen(after);
    }
}
