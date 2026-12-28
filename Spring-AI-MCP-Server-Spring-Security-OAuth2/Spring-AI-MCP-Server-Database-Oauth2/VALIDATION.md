# Validation performed

- XML, YAML, and JSON configuration parsing: passed.
- Standalone Java smoke test of TransactionStatusRules and model records:
  passed FAILED, SETTLED, PENDING, UNKNOWN, NOT_FOUND, INCOMPLETE and chronological sorting. Compiled with Java 17 source/target settings and executed using Java 21.
- Full Maven test/build: attempted, but dependency resolution was blocked by the execution environment's Maven Central connectivity. The seven JUnit tests are included but were not run here.
- MySQL/PostgreSQL Docker Compose and actual Copilot MCP integration: not run here (Docker and Copilot are not installed). Follow README.md on your Windows machine.

To repeat pure rule smoke tests with an installed JDK (PowerShell from project root):

```powershell
New-Item -ItemType Directory -Force target/rule-smoke | Out-Null
$models = (Get-ChildItem src/main/java/com/example/transactionmcp/model/*.java).FullName
javac --release 17 -d target/rule-smoke $models src/main/java/com/example/transactionmcp/service/TransactionStatusRules.java scripts/RulesSmoke.java
java -cp target/rule-smoke RulesSmoke
```

The Docker database SQL fixtures use only synthetic data. The REST smoke script and Copilot examples exercise the running server after Docker initialization.
