package com.example.transactionmcp.tool;

import com.example.transactionmcp.model.InvestigationReport;
import com.example.transactionmcp.model.TableResult;
import com.example.transactionmcp.service.TransactionInvestigationService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

@Component
public class TransactionTools {
    private final TransactionInvestigationService service;
    public TransactionTools(TransactionInvestigationService service) {
        this.service = service;
    }

    @Tool(name = "list_transaction_tables", description = "List the six permitted transaction tables and their expected columns in MySQL and PostgreSQL.")
    public List<Map<String,String>> listTransactionTables() {
        return service.tables();
    }

    @Tool(name = "find_transaction_in_table", description = "Read matching transaction records from one permitted table. No writes or arbitrary SQL.")
    public TableResult findTransactionInTable(
            @ToolParam(description = "mysql or postgres") String database,
            @ToolParam(description = "Permitted table name from list_transaction_tables") String table,
            @ToolParam(description = "Exact transaction ID, e.g. TXN10001") String transactionId) {
        return service.find(database, table, transactionId);
    }

    @Tool(name = "investigate_transaction", description = "Search all six permitted tables across both databases, sort timeline in UTC, and determine status from demo business rules. Use this for a full investigation.")
    public InvestigationReport investigateTransaction(
            @ToolParam(description = "Exact transaction ID, e.g. TXN10001") String transactionId) {
        return service.investigate(transactionId);
    }
}
