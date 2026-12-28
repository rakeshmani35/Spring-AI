package com.example.transactionmcp.model;

import java.util.List;

public record InvestigationReport(String transactionId, String status, String explanation,
                                  boolean complete, List<TableResult> tables,
                                  List<TransactionEvent> timeline) {}
