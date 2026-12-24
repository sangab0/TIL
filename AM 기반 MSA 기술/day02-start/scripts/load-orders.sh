#!/usr/bin/env bash
WORKERS=${1:-30}
PER_WORKER=${2:-200}
URLS=${3:-http://localhost:8080/orders}
BODY='{"memberId":1,"productId":1,"quantity":1}'

IFS=',' read -r -a TARGETS <<< "$URLS"
echo "주문 요청 $((WORKERS * PER_WORKER))건을 $WORKERS 갈래로 보냅니다"
echo "보내는 곳: $URLS"
for w in $(seq "$WORKERS"); do
  (
    for i in $(seq "$PER_WORKER"); do
      url=${TARGETS[$(( (w + i) % ${#TARGETS[@]} ))]}
      curl -s -o /dev/null -X POST "$url" -H "Content-Type: application/json" -d "$BODY"
    done
  ) &
done
wait
echo "끝"
