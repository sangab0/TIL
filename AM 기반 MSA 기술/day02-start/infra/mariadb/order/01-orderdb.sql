-- order-db 가 처음 뜰 때 한 번 실행된다. orders 계정은 orderdb 에만 권한이 있다
CREATE DATABASE orderdb;
CREATE USER 'orders'@'%' IDENTIFIED BY 'orders1234';
GRANT ALL ON orderdb.* TO 'orders'@'%';
