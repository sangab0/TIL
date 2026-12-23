param(
    [int]$Workers = 30,
    [int]$PerWorker = 200,
    [string]$Url = "http://localhost:8080/orders"
)

$body = '{"memberId":1,"productId":1,"quantity":1}'
Write-Host "주문 요청 $($Workers * $PerWorker)건을 $Workers 갈래로 보냅니다"

$jobs = 1..$Workers | ForEach-Object {
    Start-Job -ScriptBlock {
        param($n, $url, $body)
        for ($i = 0; $i -lt $n; $i++) {
            try { Invoke-RestMethod -Method Post -Uri $url -ContentType "application/json" -Body $body | Out-Null } catch {}
        }
    } -ArgumentList $PerWorker, $Url, $body
}
$jobs | Wait-Job | Out-Null
$jobs | Remove-Job
Write-Host "끝"
