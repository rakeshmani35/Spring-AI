# Spring-AI-MCP-Server-Database

Approach 1: GitHub Copilot is the MCP client and AI agent. This Spring Boot application is the custom MCP server, not an LLM client. No OpenAI key, ChatClient, embeddings, vector database or model starter is required.

## Architecture

```text
Developer (IntelliJ / VS Code)
        |
GitHub Copilot Agent Mode (LLM + MCP client)
        |  Streamable HTTP /mcp
Spring Boot + Spring AI (MCP server)
        |
TransactionTools -> TransactionInvestigationService
        |
TransactionRepository (read-only prepared SQL)
       / \
  MySQL   PostgreSQL
```

Two HikariCP data sources, two JdbcTemplates, six allowlisted tables.
Java 17, Maven, Spring Boot 3.5.15, Spring AI 1.1.8 (compatible GA release pair).
The project uses @Tool + MethodToolCallbackProvider to expose MCP tools automatically.
Spring Boot 3.5 was selected for a stable learning baseline rather than using a milestone release.

## 1. Prerequisites

- JDK 17 or 21, Maven 3.9+, IntelliJ IDEA Community, Docker Desktop running.
- GitHub Copilot plugin installed and signed in; Agent mode and MCP enabled for your plan/organization.
- The app uses localhost port 9292; DB ports are 3307 (MySQL) and 5433 (PostgreSQL), avoiding the usual 3306/5432 conflicts. Check if these are available.

## 2. Open and start databases

Extract ZIP. Open the folder containing pom.xml in IntelliJ as a Maven project, set JDK 17 or 21, and reload Maven. In the IntelliJ PowerShell terminal:

```powershell
docker compose up -d --wait
docker compose ps
```

Both containers should be healthy. SQL fixtures run automatically on the first initialization of their named volumes. This lab uses local-only demo credentials.

Database connections (DBeaver / IntelliJ database tools optional):

| DB | Host | Port | Database | Username | Password |
|---|---|---:|---|---|---|
| MySQL | 127.0.0.1 | 3307 | transaction_db | transaction_reader | demo-reader-password |
| PostgreSQL | 127.0.0.1 | 5433 | transaction_db | transaction_reader | demo-reader-password |

All six tables have id, transaction_id, event_time (UTC), status and detail columns. MySQL holds transaction_master, transaction_validation, fraud_check. PostgreSQL holds payment_processing, settlement, transaction_audit.

## 3. Start application

Run TransactionMcpApplication in IntelliJ, or from the project terminal:

```powershell
mvn clean test
mvn spring-boot:run
```

The REST debug endpoints are only for testing the same service independently from Copilot. Open in a browser or PowerShell:

```powershell
Invoke-RestMethod http://127.0.0.1:9292/api/tables
Invoke-RestMethod http://127.0.0.1:9292/api/transactions/TXN10001 | ConvertTo-Json -Depth 12
```

Or use `scripts/test-rest.ps1` in a second terminal after the app starts.

Expected statuses:

| Transaction | Status | Reason |
|---|---|---|
| TXN10001 | FAILED | Payment gateway timeout (recorded detail) |
| TXN10002 | SETTLED | Settlement confirmed |
| TXN10003 | PENDING | Payment gateway confirmation outstanding |
| TXN99999 | NOT_FOUND | No matching records in any permitted table |

TXN10001 expected chronological evidence (UTC, 2026-12-25):
10:00:01 created, 10:00:02 validated, 10:00:03 fraud checks passed,
10:00:04 processing, 10:00:05 failed, 10:00:06 audit failure recorded.
There is no settlement record. Empty table results are not errors.

## 4. Connect GitHub Copilot in IntelliJ

1. Open Copilot Chat and switch to Agent mode.
2. Open the tools/MCP configuration icon and choose Add MCP Tools (wording can vary by plugin version).
3. Merge the entry in jetbrains-mcp-example.json into Copilot's existing mcp.json. Do not overwrite other server entries.

```json
{
  "servers": {
    "transaction-investigation": {
      "url": "http://127.0.0.1:9292/mcp"
    }
  }
}
```

4. Save, refresh/restart the MCP connection, and check that three tools are available. Approve calls when prompted. For VS Code, .vscode/mcp.json is already included; start the server from its MCP controls.
5. Do not use a browser GET to /mcp as a health check; MCP is a JSON-RPC protocol, not a normal REST API.

Ask Copilot:
- "Use the transaction-investigation MCP server to investigate TXN10001. Search all permitted tables and display the UTC timeline, status, failure reason and supporting record IDs."
- "List the transaction tables available in MySQL and PostgreSQL using MCP."
- "Find TXN10002 in postgres settlement using the MCP tool."
- "Investigate TXN10003. Explain whether processing has completed."
- "Investigate TXN99999. Do not guess if no rows are found."

Copilot should call the tools, display returned evidence, and summarize. If it merely describes code, explicitly select/enable the MCP tools and ask it to call them.

## 5. Understand the implementation

- DatabaseConfig: manual configuration because there are two independent data sources.
- TableSource: explicit allowlist of known tables (not arbitrary discovery).
- TransactionRepository: exact ID query for each table, bound parameter, indexed lookup, five-second query timeout, at most 100 rows per table. Newest records retained if limit exceeded.
- TransactionInvestigationService: aggregates results, normalizes the fixture timestamps to UTC, sorts events, evaluates a simple demo lifecycle rule. Audit events cannot override a business state. Ties are ordered by stage for status, database/table/id for display; this is not true distributed causality.
- TransactionTools: 3 @Tool methods exposed through McpToolConfig.
- TransactionController: local REST debug interface (no model calls).
- .github/copilot-instructions.md: optional repository instructions; enforce actual security in the application and database, never in prompt text alone.

The MCP tool catalog:
- list_transaction_tables(): configured catalog and expected columns, not live metadata discovery.
- find_transaction_in_table(database, table, transactionId): read one allowlisted table.
- investigate_transaction(transactionId): read all six permitted tables, return UTC timeline and status.
  
To add more tables: add schema/fixture, SELECT grant, TableSource enum entry, adapt the business rules if needed.

## 6. Safety / limitations

- All data and credentials are fictional and intentionally local. Database grants enforce SELECT-only access on chosen tables; the pools also request read-only connections. Never reuse these demo passwords outside this lab.
- No arbitrary SQL, write, retry or payment API is exposed. Identifiers come from the allowlist, not user input. Local HTTP is unauthenticated and bound to loopback. For enterprise use add auth, authorization, audit, limits, field masking and approved network/model data handling.
- "Complete" means every configured table was queried without truncation, not that the distributed database reads are transactionally consistent. If any table is inaccessible, a query is truncated, or data cannot be retrieved, status is INCOMPLETE. The tool never equates missing evidence with failed status.
- Sources use UTC wall-clock timestamp columns by design; real systems require explicit timezone/clock-drift and correlation handling. The latest lifecycle record rule is a demonstration, not a universal transaction state machine. A gateway timeout is recorded evidence, not proof that money did not move.
- GitHub Copilot may send tool results to its model provider. Use only synthetic data until approved for the real data and configuration.
- Status can be calculated deterministically; Copilot provides reasoning/summary. Approach 2 can reuse these tools in another application with ChatClient and a model.
- SQL init is first-run only. Use `docker compose down` to keep data. To reset this dedicated lab only, `docker compose down -v` deletes this project's DB volumes and all data in them. Then run up again.

## 7. Troubleshooting

- Port in use: change SERVER_PORT and corresponding MCP/REST URLs; or adjust host DB ports in compose.yaml and MYSQL_URL/POSTGRES_URL.
- Database refused: check `docker compose ps` and `docker compose logs mysql postgres` and wait for healthy.
- MCP tools missing: confirm /mcp, Agent mode, MCP policy, and app logs. Check port and server start.
- No LLM key requested: correct, because this server is only a tool provider.
- If you're on another Spring version, use the matching Spring AI release documentation. Do not mix arbitrary Spring Boot and AI versions.

## References

- https://docs.github.com/en/copilot/how-tos/copilot-in-your-ide/customize-copilot/extend-copilot-with-tools-and-context/extend-copilot-chat-with-mcp
- https://docs.spring.io/spring-ai/reference/1.1/api/mcp/mcp-overview.html
- https://spring.io/blog/2026/06/12/spring-ai-1-1-8-1-0-9-avaialble-now/
