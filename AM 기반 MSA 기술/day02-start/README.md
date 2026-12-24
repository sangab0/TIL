# Day 2 시작 코드: 첫 분리, 주문 서비스

오늘은 이 폴더(`day02-start`)를 IDE로 엽니다. 어제의 완성 코드에서 `docs/`, `scripts/` 만 바깥에 두고, 나머지 프로젝트 전체를 `shop-monolith/` 폴더 안으로 옮겨 둔 것입니다. 안의 코드는 어제와 같습니다.
오늘은 `shop-monolith/` 옆에 `order-service/` 폴더를 직접 만들고, 어제 친 주문 코드를 그리로 옮깁니다. 어제 자기 코드가 잘 돌던 분은 그 코드를 `shop-monolith/` 에 넣어 써도 됩니다. 그때도 TODO 1-3 ~ 1-5 는 똑같이 합니다.
오늘부터는 애플리케이션도 DB도 모두 컨테이너로 띄웁니다. 컨테이너마다 CPU 와 메모리 한도를 걸어 두고, 주문을 떼어 내기 전과 뒤의 부하 테스트 숫자를 비교합니다.
실습은 늘 강사가 슬라이드로 "지금부터 할 것"을 보여 주고 먼저 시연한 뒤에 합니다. 라이브 코딩 시간에는 손으로 직접 칩니다. 혼자 하는 시간도 먼저 직접 합니다. 막히면 강사나 옆 사람에게 먼저 묻고, 그래도 안 풀릴 때 AI의 도움을 받습니다.

## 오늘 하는 순서
| 교시 | 시간 | 할 일 | 방식 |
|---|---|---|---|
| 2 | 10:35–10:50 | 실습 A-1 | 강사 시연을 먼저 봅니다 |
| 3 | 10:55–11:30 | 실습 A-1 | 혼자 하기 (35분). 점심 전에 컨테이너 세 개가 떠 있어야 합니다 |
| 4 | 13:00–13:50 | 부하 테스트(모놀리식 한 대), 실습 A-2 | 강사 시연, 라이브 코딩 |
| 5 | 14:00–14:50 | 실습 A-3, A-4 | 라이브 코딩 |
| 6 | 15:00–15:50 | A-4 마무리, 실습 B-1 | 강사 시연 10분 뒤 혼자 하기 |
| 8 | 17:00–17:50 | 실습 B-2, 부하 비교 | 강사 시연 8분 뒤 혼자 하기 |

## 폴더
| 폴더 | 내용 |
|---|---|
| `shop-monolith/` | 어제의 모놀리식 (회원, 상품, 주문). 포트 8080. 이미지를 만드는 `Dockerfile` 이 새로 있다 |
| `order-service/` | 아직 없다. 실습 A-2 에서 직접 만든다. 포트 8081 |
| `infra/compose.yaml` | 컨테이너 설정. DB 서버 두 대(`shop-db` 3306, `order-db` 3307)와 모놀리식. 컨테이너마다 `cpus`, `mem_limit` 한도 |
| `infra/mariadb/shop`, `infra/mariadb/order` | DB 서버가 처음 뜰 때 도는 SQL. `shop-db` 에 shopdb·shop 계정, `order-db` 에 orderdb·orders 계정 |
| `scripts/` | 부하·측정 스크립트, SQL 파일, SQL 실행 스크립트 |
| `docs/debts.md` | 빚 목록. 서비스를 나누면서 걷어 낸 기능을 적는다 |
| `requests.http` | 요청 모음 |

어제 코드와 다른 곳은 폴더 위치뿐입니다. 고칠 자리에는 `TODO` 주석을 달아 두었습니다.

## 준비물
JDK 21, Docker Desktop(켜 둔 상태). 3306, 3307 포트를 쓰는 다른 MySQL·MariaDB 가 있으면 멈춥니다.
이미지는 미리 받아 둡니다: `docker pull mariadb:11.8`, `docker pull eclipse-temurin:21-jre`

## 실행
명령은 모두 이 폴더(작업 공간 최상위)에서 시작합니다. 코드를 고친 뒤에는 늘 **bootJar → up --build** 입니다. bootJar 를 빼먹으면 고치기 전의 jar 가 들어갑니다.
```
cd shop-monolith
.\gradlew.bat bootJar                                # macOS·Linux: ./gradlew bootJar
cd ..
docker compose -f infra/compose.yaml up -d --build   # 전부 띄운다
docker compose -f infra/compose.yaml up -d --build shop-monolith   # 하나만 다시 만들어 띄운다
docker compose -f infra/compose.yaml ps              # 상태
docker compose -f infra/compose.yaml logs shop-monolith --tail 50  # 로그 (-f 는 계속 보기)
docker stats --no-stream                             # 컨테이너마다 CPU, 메모리
```
두 서버의 테이블 목록 (단계가 끝날 때마다 칩니다):
```
docker compose -f infra/compose.yaml exec shop-db mariadb -ushop -pshop1234 shopdb -e "SHOW TABLES"
docker compose -f infra/compose.yaml exec order-db mariadb -uorders -porders1234 orderdb -e "SHOW TABLES"
```
SQL 파일은 어느 서버에서 돌릴지 정해서 실행합니다: `.\scripts\run-sql.ps1 shop-db scripts\rename-price.sql` (macOS·Linux: `./scripts/run-sql.sh shop-db scripts/rename-price.sql`).
처음 상태로 되돌리려면 `docker compose -f infra/compose.yaml down -v` 뒤에 다시 `up -d --build` 합니다.

## 실습 A
표의 순서 번호는 슬라이드 실습 장의 단계 번호와 같습니다. `2-4` 는 실습 A-2 의 4단계이고, 코드의 `TODO 2-4` 가 그 단계에서 채울 자리입니다. 한 단계에 채울 자리가 여럿이면 `TODO 2-4-1`, `TODO 2-4-2` 처럼 뒤에 번호를 하나 더 붙였습니다.

### A-1. DB 서버 두 대와 모놀리식을 컨테이너로 띄운다 (3교시, 혼자 하기)
2교시 끝에 강사가 처음부터 끝까지 먼저 보여 줍니다. 코드의 `TODO 1-3` ~ `TODO 1-5` 주석에 드라이버 이름과 접속 주소가 적혀 있습니다.

| 순서 | 파일 | 할 일 |
|---|---|---|
| 1-1 | `infra/compose.yaml` | 읽어 본다. DB 서버 두 대, 모놀리식, 그리고 `cpus`·`mem_limit` 한도 |
| 1-2 | `shop-monolith/Dockerfile` | 읽어 본다. `build/libs` 의 jar 를 이미지에 넣는다 |
| 1-3 | `shop-monolith/build.gradle` | H2를 빼고 MariaDB 드라이버를 넣는다 |
| 1-4 | `shop-monolith/src/main/resources/application.yml` | 접속 주소를 `jdbc:mariadb://shop-db:3306/shopdb` 로, `ddl-auto` 를 `update` 로 바꾼다. `localhost` 가 아니라 compose 의 서비스 이름 `shop-db` 를 적는다 |
| 1-5 | `shop-monolith/.../common/DataInitializer.java` | 데이터가 이미 있으면 넣지 않고 끝낸다. MariaDB 는 다시 띄워도 데이터가 남기 때문이다 |
| 1-6 | | `shop-monolith` 에서 bootJar, 최상위에서 `up -d --build`. `ps` 로 상태를 보고 `localhost:8080/products` 를 연다 |

확인: 컨테이너 세 개가 떠 있다(`shop-db`, `order-db` 는 healthy). `localhost:8080/products` 가 어제처럼 나온다. `shop-db` 의 shopdb 에 `members`, `products`, `orders` 테이블이 있고 `order-db` 는 비어 있다.
위 "실행"의 테이블 목록 두 줄은 단계가 끝날 때마다 다시 칩니다. 두 서버의 테이블이 이렇게 바뀌어 갑니다.

| 시점 | shop-db 서버 (shopdb) | order-db 서버 (orderdb) | 주문 서비스가 들어가는 곳 |
|---|---|---|---|
| A-1 끝 | members, products, orders | (비어 있다) | (아직 없다) |
| A-2 끝 | members, products, orders | (비어 있다) | shop-db · shop 계정 |
| A-4 끝 | members, products, orders (옮기기 전 주문) | orders | order-db · orders 계정 |
| B-1 끝 | members, products | orders | order-db · orders 계정 |

### 부하 테스트: 모놀리식 한 대 (4교시, 강사 시연)
어제 못 한 부하 테스트입니다. 각자 따라 해도 됩니다. 상품 조회 평균을 적어 두고 8교시에 비교합니다.
```
.\scripts\load-orders.ps1          # 터미널 1. 주문 6000건을 8080 으로. 몇 분 걸린다
.\scripts\measure-products.ps1     # 터미널 2. 15초 뒤
docker stats --no-stream            # 터미널 2
```

### A-2. order-service 를 만들어 컨테이너로 띄운다 (4교시, 라이브 코딩)
| 순서 | 파일 | 할 일 |
|---|---|---|
| 2-1 | `order-service/` | 작업 공간 최상위에 폴더를 만든다. `shop-monolith/` 의 `gradlew`, `gradlew.bat`, `gradle/`, `build.gradle`, `settings.gradle`, `Dockerfile` 을 복사한다 |
| 2-2 | `order-service/settings.gradle`, `build.gradle`, `.../OrderServiceApplication.java` | 프로젝트 이름을 `order-service` 로 바꾼다. 의존성에서 `spring-boot-starter-security` 를 지우고(남기면 모든 요청이 401) `spring-boot-starter-data-jpa-test` 를 더한다. `Dockerfile` 의 `EXPOSE` 를 8081 로 바꾼다. 시작 클래스를 만든다 |
| 2-3 | `order-service/.../order/`, `common/` | 모놀리식의 `order` 패키지와 `common` 의 예외 클래스 네 개(`BusinessException`, `NotFoundException`, `ErrorResponse`, `GlobalExceptionHandler`)를 복사한다. 빌드하면 컴파일 오류가 난다 |
| 2-4 | `order-service/.../member/`, `product/` | 오류를 없애려고 `Member`, `MemberRepository`, `Product`, `ProductRepository` 를 복사한다 |
| 2-5 | `order-service/src/main/resources/application.yml`, `requests.http` | 모놀리식 것을 복사해 고친다: 이름 `order-service`, 포트 8081, DB는 같은 `shop-db` 의 `shopdb`, `ddl-auto: none`, `show-sql: true`. tomcat·hikari 한도는 그대로 둔다. 주문 요청의 주소를 `localhost:8081` 로 바꾼다 |
| 2-6 | `infra/compose.yaml` | `shop-monolith` 블록을 복사해 `order-service` 블록을 만든다 (이름, `build: ../order-service`, 포트 8081). bootJar 뒤에 `up -d --build order-service` 로 띄우고 주문을 보낸다 |

확인: 8081로 보낸 주문이 201이다. 8080의 상품 조회에서 재고가 줄어 있다.

### A-3. 컬럼 이름 하나를 바꿔 깨뜨린다 (5교시, 라이브 코딩)
| 순서 | 파일 | 할 일 |
|---|---|---|
| 3-1 | `shop-monolith/.../product/Product.java` | `price` 의 컬럼 이름을 `unit_price` 로 적는다 |
| 3-2 | `scripts/rename-price.sql` | `.\scripts\run-sql.ps1 shop-db scripts\rename-price.sql` (컬럼 이름 `price` → `unit_price`) |
| 3-3 | | 모놀리식만 bootJar → `up -d --build shop-monolith`. 상품 조회를 확인한다 |
| 3-4 | `requests.http` | 주문 서비스는 그대로 둔 채 8081로 주문을 보낸다 |
| 3-5 | | `docker compose -f infra/compose.yaml logs order-service` 에서 오류 원인을 찾는다 |

### A-4. 주문 DB를 나누고 식별자만 남긴다 (5교시 라이브 코딩, 남은 단계는 6교시 앞부분에 혼자)
| 순서 | 파일 | 할 일 |
|---|---|---|
| 4-1 | `order-service/src/main/resources/application.yml`, `infra/compose.yaml` | 접속 주소 `jdbc:mariadb://order-db:3306/orderdb`, 계정 `orders`, `ddl-auto: update`. compose 의 `order-service` 블록 `depends_on` 을 `order-db` 로 |
| 4-2 | `order-service/.../order/Order.java`, `OrderResponse.java` | `Order`: `Member`, `Product` 연관관계를 `memberId`, `productId` 로 바꾼다. 총액(`totalPrice`)도 지운다 (가격을 읽을 수 없다). `OrderResponse`: 상품 이름과 총액을 빼고 식별자만 남긴다 |
| 4-3 | `order-service/.../member/`, `product/` | 복사해 온 `Member`, `Product` 엔티티와 리포지토리를 지운다 |
| 4-4 | `order-service/.../order/OrderService.java`, `docs/debts.md` | 회원·상품 확인과 재고 차감을 걷어 낸다. 걷어 낸 것을 빚 목록에 적는다 |
| 4-5 | `scripts/migrate-orders.ps1` | bootJar → `up -d --build order-service` 로 `orderdb.orders` 테이블이 생긴 뒤, **새 주문을 넣기 전에** `.\scripts\migrate-orders.ps1` 을 실행한다. 서버가 둘이라 shop-db 에서 읽어 order-db 에 넣는다. 새 주문을 먼저 넣으면 주문 번호가 겹쳐 `Duplicate entry` 오류가 난다 |

확인: 8081로 보낸 주문이 201이고 `order-db` 에 저장된다. 주문해도 8080의 재고는 줄지 않는다.

## 실습 B (혼자 하기)

### B-1. 모놀리식에서 주문을 걷어 낸다 (6교시, 50분)
A-4를 못 마쳤으면 앞 15분 동안 먼저 마무리합니다. 강사가 B1, B2-1, B2-2 까지 먼저 시연합니다. `OrderClient` 코드는 덱의 "모놀리식이 주문 서비스를 부릅니다" 슬라이드에 있습니다.

| 순서 | 파일 | 할 일 |
|---|---|---|
| B1 | `shop-monolith/.../order/`, `scripts/drop-orders.sql` | 패키지를 지운다. 지워도 모놀리식은 컴파일된다. `shop-db` 의 `orders` 테이블도 지운다: `.\scripts\run-sql.ps1 shop-db scripts\drop-orders.sql`. 테이블 목록을 다시 본다 |
| B2-1 | `shop-monolith/build.gradle` | `spring-boot-starter-restclient` 를 넣는다 |
| B2-2 | `shop-monolith/src/main/resources/application.yml` | `shop.order-service.url` 에 주문 서비스의 주소를 적는다. 컨테이너 안에서 부르므로 `http://order-service:8081` |
| B2-3 | `shop-monolith/.../member/OrderSummary.java` | 주문 서비스 응답을 받을 record |
| B2-4 | `shop-monolith/.../member/OrderClient.java` | `RestClient` 로 주문 서비스의 `GET /orders?memberId=` 를 호출한다 |
| B2-5 | `shop-monolith/.../member/MemberService.java`, `MemberController.java` | 회원의 주문 내역 `GET /members/{id}/orders` 를 새로 만든다. 주문은 `OrderClient` 로 주문 서비스에 묻는다. bootJar → `up -d --build shop-monolith` |

완료 기준: 모놀리식에 주문 코드와 주문 테이블이 없다. 모놀리식이 다시 뜬다. 모놀리식의 회원 주문 내역(`GET /members/{id}/orders`)이 주문 서비스에서 온다.

### B-2. 주문 서비스를 2개로 늘린다 (8교시, 50분)
주문 서비스만 고치므로 B-1을 못 마쳤어도 바로 할 수 있습니다. 강사가 order-service-2 를 띄우는 데까지 먼저 시연합니다.

| 순서 | 파일 | 할 일 |
|---|---|---|
| B3 | `order-service/.../order/OrderController.java` | 어느 인스턴스가 받았는지 보이게 주문 생성과 조회 로그에 포트를 찍는다(`port=8081`). 그다음 `infra/compose.yaml` 에 `order-service-2` 블록을 더한다 (TODO B3-2: 포트 `8082:8082`, `environment: SERVER_PORT: 8082`, `depends_on` 은 order-db). bootJar → `up -d --build order-service order-service-2` |
| B4 | `scripts/load-orders`, `scripts/measure-products` | 주소 두 개를 주고 부하를 나눈다. 부하 중에 상품 조회 시간과 `docker stats` 를 보고 4교시 숫자와 비교한다 (아래 명령) |
| B5 | `order-service/.../order/` | 선택 실습. 주문 조회 API를 다듬는다: `GET /orders?memberId=&page=&size=`, 최신순. `memberId` 가 없으면 전체를 준다 |

```
docker compose -f infra/compose.yaml logs -f order-service order-service-2     # 터미널 1
.\scripts\load-orders.ps1 -Urls http://localhost:8081/orders,http://localhost:8082/orders   # 터미널 2
.\scripts\measure-products.ps1                                                  # 터미널 3. 15초 뒤
docker stats --no-stream                                                        # 터미널 3
```
macOS·Linux: `./scripts/load-orders.sh 30 200 http://localhost:8081/orders,http://localhost:8082/orders`

완료 기준: 두 인스턴스의 로그에 `port=8081`, `port=8082` 가 나뉘어 찍힌다. 주문 부하 중에도 상품 조회가 4교시만큼 느려지지 않는다. `docker stats` 에서 부하가 주문 서비스 쪽에 걸려 있다.

### 실습 B 힌트
먼저 20분쯤 스스로 해 보고, 막히면 봅니다. 낱말만 적었습니다. 쓰는 법은 찾아서 채웁니다.
| 단계 | 힌트 |
|---|---|
| B3 포트를 바꿔 띄우기 | Spring Boot 는 환경 변수 `SERVER_PORT` 를 `server.port` 로 읽는다. compose 의 `environment` 에 적는다 |
| B3 포트 로그 | 실행 중인 포트는 Spring 의 `Environment` 에서 `local.server.port` 라는 이름으로 읽는다. 로그는 Lombok 의 `@Slf4j` 와 `log.info` |
| B3 로그가 안 보인다 | `application.yml` 의 `show-sql` 을 뺀다. SQL 로그에 포트 로그가 묻힌다 |
| B5 페이지와 정렬 | Spring Data 의 `Pageable`, `PageRequest.of(page, size, 정렬)`, `Sort.by(...)`. 리포지토리 메서드가 `Pageable` 을 마지막 인자로 받게 한다 |
| B5 `memberId` 가 없을 때 | `@RequestParam(required = false)`. 값이 없으면 `findAll(pageable)` |
