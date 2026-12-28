package com.example.transactionmcp.service;

import com.example.transactionmcp.model.*;
import java.util.*;

// Pure business logic: independent of Spring, MCP and database connectivity.
public final class TransactionStatusRules {
    private TransactionStatusRules() {}

    private static final Comparator<TransactionEvent> CHRONOLOGICAL =
            Comparator.comparing(TransactionEvent::timestamp)
                    .thenComparing(TransactionEvent::database)
                    .thenComparing(TransactionEvent::table)
                    .thenComparingLong(TransactionEvent::recordId);

    public static InvestigationReport evaluate(String id, List<TableResult> tables) {
        List<TransactionEvent> timeline = tables.stream().flatMap(t -> t.events().stream())
                .sorted(CHRONOLOGICAL).toList();
        boolean complete = tables.stream().allMatch(TableResult::complete);
        if (!complete)
            return new InvestigationReport(id, "INCOMPLETE", "One or more tables were unavailable or truncated; no definitive status can be reported.", false, tables, timeline);
        if (timeline.isEmpty())
            return new InvestigationReport(id, "NOT_FOUND", "No matching records in the six permitted tables.", true, tables, timeline);

        // Demo business rules: latest meaningful lifecycle event wins. Audit events are evidence,
        // not authoritative state transitions. Equal timestamps use stage priority, then record ID.
        List<TransactionEvent> lifecycle = timeline.stream()
                .filter(e -> !e.table().equals(TableSource.AUDIT.table())).toList();
        Optional<TransactionEvent> latest = lifecycle.stream()
                .max(Comparator.comparing(TransactionEvent::timestamp)
                        .thenComparingInt(e -> TableSource.resolve(e.database(), e.table()).ordinal())
                        .thenComparingLong(TransactionEvent::recordId));
        if (latest.isEmpty())
            return new InvestigationReport(id, "UNKNOWN", "Only audit evidence was found.", true, tables, timeline);
        TransactionEvent event = latest.get();
        String status = switch (event.status()) {
            case "FAILED", "REJECTED" -> "FAILED";
            case "SETTLED" -> "SETTLED";
            case "CREATED", "VALIDATED", "PASSED", "PROCESSING", "PROCESSED", "PENDING" -> "PENDING";
            default -> "UNKNOWN";
        };
        String reason = "Latest lifecycle record: " + event.database() + "." + event.table()
                + " #" + event.recordId() + " (" + event.status() + "). Recorded detail: " + event.detail();
        return new InvestigationReport(id, status, reason, true, tables, timeline);
    }
}
