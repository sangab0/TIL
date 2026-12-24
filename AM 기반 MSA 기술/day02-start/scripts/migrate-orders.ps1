# 실습 A-4: 주문 서비스를 order-db 로 한 번 띄워 테이블이 생긴 뒤, 새 주문을 넣기 전에 실행한다
$compose = Join-Path $PSScriptRoot "..\infra\compose.yaml"
$sql = Join-Path $PSScriptRoot "migrate-orders.sql"
$rows = Get-Content -Raw $sql | docker compose -f $compose exec -T shop-db mariadb -uroot -proot1234 -N
if (-not $rows) { Write-Host "옮길 주문이 없습니다"; exit 0 }
$rows | docker compose -f $compose exec -T order-db mariadb -uroot -proot1234 orderdb
if ($LASTEXITCODE -eq 0) { Write-Host "주문 $(@($rows).Count)건을 shop-db 에서 order-db 로 옮겼습니다" }
