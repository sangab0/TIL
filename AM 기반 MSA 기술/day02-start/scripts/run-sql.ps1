# 사용법: .\scripts\run-sql.ps1 shop-db scripts\rename-price.sql  (root 계정으로 그 DB 서버에서 실행한다)
param(
    [Parameter(Mandatory = $true)][ValidateSet("shop-db", "order-db")][string]$Server,
    [Parameter(Mandatory = $true)][string]$File
)

$compose = Join-Path $PSScriptRoot "..\infra\compose.yaml"
Get-Content -Raw $File | docker compose -f $compose exec -T $Server mariadb -uroot -proot1234
if ($LASTEXITCODE -eq 0) { Write-Host "실행했습니다: $Server <- $File" }
