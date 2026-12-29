param(
    [int]$Workers = 30,
    [int]$PerWorker = 200,
    [string[]]$Urls = @("http://localhost:8080/orders")
)

$body = '{"memberId":1,"productId":1,"quantity":1}'
$urlList = $Urls -join ","
Write-Host "주문 요청 $($Workers * $PerWorker)건을 $Workers 갈래로 보냅니다"
Write-Host "보내는 곳: $urlList"

$jobs = 1..$Workers | ForEach-Object {
    Start-Job -ScriptBlock {
        param($worker, $n, $urlList, $body)
        $targets = $urlList -split ","
        for ($i = 0; $i -lt $n; $i++) {
            $url = $targets[($worker + $i) % $targets.Count]
            try { Invoke-RestMethod -Method Post -Uri $url -ContentType "application/json" -Body $body | Out-Null } catch {}
        }
    } -ArgumentList $_, $PerWorker, $urlList, $body
}
$jobs | Wait-Job | Out-Null
$jobs | Remove-Job
Write-Host "끝"
