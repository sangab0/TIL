-- shop-db 가 처음 뜰 때 한 번 실행된다. shop 계정은 shopdb 에만 권한이 있다
CREATE DATABASE shopdb;
CREATE USER 'shop'@'%' IDENTIFIED BY 'shop1234';
GRANT ALL ON shopdb.* TO 'shop'@'%';
