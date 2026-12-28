package com.example.transactionmcp.service;

import com.example.transactionmcp.model.*;
import com.example.transactionmcp.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionInvestigationServiceTest {
    private final TransactionRepository repo = mock(TransactionRepository.class);
    private final TransactionInvestigationService service = new TransactionInvestigationService(repo);

    @BeforeEach
    void setup() {
        for (TableSource s : TableSource.values())
            when(repo.find(s, "TXN10001")).thenReturn(new TableResult(s.database(), s.table(), "OK", List.of(), ""));
    }

    private void event(TableSource s, String time, String status) {
        TransactionEvent e = new TransactionEvent(s.database(), s.table(), 1, "TXN10001",
                Instant.parse("2026-12-25T" + time + "Z"), status, "sample evidence");
        when(repo.find(s, "TXN10001")).thenReturn(new TableResult(s.database(), s.table(), "OK", List.of(e), ""));
    }

    @Test void failureAndAuditOrdering() {
        event(TableSource.MASTER, "10:00:01", "CREATED");
        event(TableSource.PAYMENT, "10:00:05", "FAILED");
        event(TableSource.AUDIT, "10:00:06", "FAILURE_RECORDED");
        InvestigationReport report = service.investigate("TXN10001");
        assertEquals("FAILED", report.status());
        assertTrue(report.complete());
        assertEquals("transaction_master", report.timeline().get(0).table());
        assertEquals("transaction_audit", report.timeline().get(2).table());
        assertEquals(6, report.tables().size());
        assertTrue(report.explanation().contains("payment_processing"));
    }

    @Test void settled() {
        event(TableSource.PAYMENT, "10:00:04", "PROCESSED");
        event(TableSource.SETTLEMENT, "10:00:05", "SETTLED");
        assertEquals("SETTLED", service.investigate("TXN10001").status());
    }

    @Test void pending() {
        event(TableSource.PAYMENT, "10:00:04", "PROCESSING");
        assertEquals("PENDING", service.investigate("TXN10001").status());
    }

    @Test void notFoundOnlyWhenAllTablesAvailable() {
        assertEquals("NOT_FOUND", service.investigate("TXN10001").status());
        when(repo.find(TableSource.PAYMENT, "TXN10001"))
                .thenReturn(new TableResult("postgres", "payment_processing", "UNAVAILABLE", List.of(), ""));
        InvestigationReport report = service.investigate("TXN10001");
        assertEquals("INCOMPLETE", report.status());
        assertFalse(report.complete());
    }

    @Test void truncatedIsIncomplete() {
        when(repo.find(TableSource.PAYMENT, "TXN10001"))
                .thenReturn(new TableResult("postgres", "payment_processing", "TRUNCATED", List.of(), ""));
        assertFalse(service.investigate("TXN10001").complete());
    }

    @Test void auditOnlyIsUnknown() {
        event(TableSource.AUDIT, "10:00:06", "FAILURE_RECORDED");
        assertEquals("UNKNOWN", service.investigate("TXN10001").status());
    }

    @Test void rejectsInvalidIdsAndUnlistedTables() {
        assertThrows(IllegalArgumentException.class, () -> service.investigate("x' OR 1=1"));
        assertThrows(IllegalArgumentException.class, () -> service.find("mysql", "users", "TXN10001"));
        assertThrows(IllegalArgumentException.class, () -> service.find("mysql", "payment_processing", "TXN10001"));
    }
}
