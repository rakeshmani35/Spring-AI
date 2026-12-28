package com.example.transactionmcp.repository;

import com.example.transactionmcp.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Repository
public class TransactionRepository {
    private static final Logger log = LoggerFactory.getLogger(TransactionRepository.class);
    private static final int MAX_ROWS = 100;
    private final JdbcTemplate mysql;
    private final JdbcTemplate postgres;

    public TransactionRepository(@Qualifier("mysqlJdbc") JdbcTemplate mysql,
                                 @Qualifier("postgresJdbc") JdbcTemplate postgres) {
        this.mysql = mysql;
        this.postgres = postgres;
    }

    public TableResult find(TableSource source, String transactionId) {
        // Each identifier is from the enum. The transaction value is a prepared-statement parameter.
        String sql = """
                SELECT id, transaction_id, event_time, status, detail
                FROM %s
                WHERE transaction_id = ?
                ORDER BY event_time DESC, id DESC
                LIMIT %d
                """.formatted(source.table(), MAX_ROWS + 1);
        JdbcTemplate jdbc = source.database().equals("mysql") ? mysql : postgres;
        try {
            List<TransactionEvent> events = jdbc.query(sql, (rs, n) -> new TransactionEvent(
                    source.database(), source.table(), rs.getLong("id"),
                    rs.getString("transaction_id"),
                    rs.getObject("event_time", LocalDateTime.class).toInstant(ZoneOffset.UTC),
                    rs.getString("status"), rs.getString("detail")), transactionId);
            boolean truncated = events.size() > MAX_ROWS;
            return new TableResult(source.database(), source.table(), truncated ? "TRUNCATED" : "OK",
                    List.copyOf(events.subList(0, Math.min(events.size(), MAX_ROWS))),
                    truncated ? "Only the latest 100 rows were retained." : "Query succeeded.");
        } catch (org.springframework.dao.DataAccessException ex) {
            log.warn("Query failed for {}.{}: {}", source.database(), source.table(),
                    ex.getClass().getSimpleName());
            return new TableResult(source.database(), source.table(), "UNAVAILABLE", List.of(),
                    "Table could not be queried. Check database connectivity and schema.");
        }
    }
}
