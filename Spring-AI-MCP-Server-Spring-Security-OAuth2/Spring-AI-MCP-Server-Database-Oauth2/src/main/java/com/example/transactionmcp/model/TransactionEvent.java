package com.example.transactionmcp.model;

import java.time.Instant;

public record TransactionEvent(String database, String table, long recordId,
                               String transactionId, Instant timestamp,
                               String status, String detail) {}
