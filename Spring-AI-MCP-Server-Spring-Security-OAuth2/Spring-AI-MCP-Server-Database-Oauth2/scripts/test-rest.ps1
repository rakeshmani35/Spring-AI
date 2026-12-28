$ErrorActionPreference = "Stop"
$cases = @{
    TXN10001 = "FAILED"
    TXN10002 = "SETTLED"
    TXN10003 = "PENDING"
    TXN99999 = "NOT_FOUND"
}
foreach ($id in $cases.Keys) {
    $report = Invoke-RestMethod "http://127.0.0.1:9292/api/transactions/$id"
    if ($report.status -ne $cases[$id] -or -not $report.complete) {
        throw "$id expected $($cases[$id]) but got $($report.status)"
    }
    Write-Host "$id : $($report.status) ($($report.timeline.Count) events)"
}
Write-Host "All four database-backed REST checks passed."
