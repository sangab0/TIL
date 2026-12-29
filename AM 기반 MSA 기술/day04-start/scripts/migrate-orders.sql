-- shop-db 의 주문을 order-db 에 넣을 INSERT 문으로 만들어 낸다. migrate-orders 스크립트가 쓴다
SELECT CONCAT('INSERT INTO orders (id, member_id, product_id, quantity, total_price, created_at) VALUES (',
              id, ', ', member_id, ', ', product_id, ', ', quantity, ', ', total_price, ', ''', created_at, ''');')
FROM shopdb.orders;
