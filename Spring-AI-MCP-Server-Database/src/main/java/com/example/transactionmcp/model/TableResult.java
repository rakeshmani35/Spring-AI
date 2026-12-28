package com.example.transactionmcp.model;

import java.util.List;

public record TableResult(String database, String table, String result,
                          List<TransactionEvent> events, String note) {
    public boolean complete() { return "OK".equals(result); }
}
