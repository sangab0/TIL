#!/usr/bin/env bash
# 실습 A-4: 주문 서비스를 order-db 로 한 번 띄워 테이블이 생긴 뒤, 새 주문을 넣기 전에 실행한다
COMPOSE="$(dirname "$0")/../infra/compose.yaml"
SQL="$(dirname "$0")/migrate-orders.sql"

docker compose -f "$COMPOSE" exec -T shop-db mariadb -uroot -proot1234 -N < "$SQL" \
  | docker compose -f "$COMPOSE" exec -T order-db mariadb -uroot -proot1234 orderdb \
  && echo "shop-db 의 주문을 order-db 로 옮겼습니다"
