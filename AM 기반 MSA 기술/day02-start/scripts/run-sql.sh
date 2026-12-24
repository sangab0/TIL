#!/usr/bin/env bash
# 사용법: ./scripts/run-sql.sh shop-db scripts/rename-price.sql
DB=${1:?"DB 서버 이름(shop-db 또는 order-db)을 적어 주세요"}
FILE=${2:?"SQL 파일 경로를 적어 주세요"}
COMPOSE="$(dirname "$0")/../infra/compose.yaml"

docker compose -f "$COMPOSE" exec -T "$DB" mariadb -uroot -proot1234 < "$FILE" && echo "실행했습니다: $DB <- $FILE"
