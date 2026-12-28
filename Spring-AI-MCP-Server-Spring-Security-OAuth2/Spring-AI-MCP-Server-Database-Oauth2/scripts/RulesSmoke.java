import java.time.Instant;
import java.util.*;
import com.example.transactionmcp.model.*;
import com.example.transactionmcp.service.TransactionStatusRules;

public class RulesSmoke {
    static TransactionEvent event(TableSource s, String time, String status) {
        return new TransactionEvent(s.database(), s.table(), 1, "TXN10001",
                Instant.parse("2026-12-25T" + time + "Z"), status, "evidence");
    }
    static List<TableResult> tables(TransactionEvent... events) {
        return Arrays.stream(TableSource.values()).map(s -> new TableResult(s.database(), s.table(), "OK",
            Arrays.stream(events).filter(e -> e.table().equals(s.table())).toList(), "")).toList();
    }
    static void check(String expected, List<TableResult> results) {
        var report = TransactionStatusRules.evaluate("TXN10001", results);
        if (!expected.equals(report.status())) throw new AssertionError(report);
        System.out.println("PASS " + expected);
    }
    public static void main(String[] args) {
        var created = event(TableSource.MASTER, "10:00:01", "CREATED");
        var failed = event(TableSource.PAYMENT, "10:00:05", "FAILED");
        var audit = event(TableSource.AUDIT, "10:00:06", "FAILURE_RECORDED");
        var settled = event(TableSource.SETTLEMENT, "11:00:05", "SETTLED");
        check("FAILED", tables(audit, failed, created));
        check("SETTLED", tables(settled, created));
        check("PENDING", tables(created));
        check("UNKNOWN", tables(audit));
        check("NOT_FOUND", tables());
        var incomplete = new ArrayList<>(tables());
        incomplete.set(0,new TableResult("mysql","transaction_master","UNAVAILABLE",List.of(),""));
        check("INCOMPLETE",incomplete);
        var timeline = TransactionStatusRules.evaluate("TXN10001",tables(audit,failed,created)).timeline();
        if (!timeline.equals(List.of(created, failed, audit))) throw new AssertionError("timeline");
        System.out.println("PASS chronological sorting");
    }
}
