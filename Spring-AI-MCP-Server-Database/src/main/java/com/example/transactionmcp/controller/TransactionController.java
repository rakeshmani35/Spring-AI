package com.example.transactionmcp.controller;

import com.example.transactionmcp.model.InvestigationReport;
import com.example.transactionmcp.service.TransactionInvestigationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

// Local debug endpoints for learning; Copilot uses /mcp, not these REST APIs.
@RestController
@RequestMapping("/api")
public class TransactionController {
    private final TransactionInvestigationService service;
    public TransactionController(TransactionInvestigationService service) { this.service = service; }

    @GetMapping("/tables")
    public List<Map<String,String>> tables() { return service.tables(); }

    @GetMapping("/transactions/{transactionId}")
    public InvestigationReport investigate(@PathVariable String transactionId) {
        try {
            return service.investigate(transactionId);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
