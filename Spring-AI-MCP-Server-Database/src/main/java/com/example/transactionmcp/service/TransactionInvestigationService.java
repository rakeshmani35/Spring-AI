package com.example.transactionmcp.service;

import com.example.transactionmcp.model.*;
import com.example.transactionmcp.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class TransactionInvestigationService {
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private final TransactionRepository repository;
    public TransactionInvestigationService(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<Map<String,String>> tables() {
        return Arrays.stream(TableSource.values())
                .map(s -> Map.of("database", s.database(), "table", s.table(),
                        "columns", "id,transaction_id,event_time,status,detail")).toList();
    }

    public TableResult find(String database, String table, String id) {
        validate(id);
        return repository.find(TableSource.resolve(database, table), id);
    }

    public InvestigationReport investigate(String id) {
        validate(id);
        List<TableResult> tables = Arrays.stream(TableSource.values())
                .map(s -> repository.find(s, id)).toList();
        return TransactionStatusRules.evaluate(id, tables);
    }

    public static void validate(String id) {
        if (id == null || !ID.matcher(id).matches())
            throw new IllegalArgumentException("transactionId must contain 1–64 letters, digits, underscores or hyphens");
    }
}
