package com.example.transactionmcp.model;

import java.util.Arrays;

// SQL identifiers are defined in code, never supplied directly by the LLM.
public enum TableSource {
    MASTER("mysql", "transaction_master"),
    VALIDATION("mysql", "transaction_validation"),
    FRAUD("mysql", "fraud_check"),
    PAYMENT("postgres", "payment_processing"),
    SETTLEMENT("postgres", "settlement"),
    AUDIT("postgres", "transaction_audit");

    private final String database;
    private final String table;
    TableSource(String database, String table) {
        this.database = database;
        this.table = table;
    }
    public String database() { return database; }
    public String table() { return table; }

    public static TableSource resolve(String database, String table) {
        return Arrays.stream(values())
                .filter(s -> s.database.equalsIgnoreCase(database) && s.table.equalsIgnoreCase(table))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Table is not permitted"));
    }
}
