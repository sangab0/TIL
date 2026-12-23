# Day 1 시작 코드

이 과정은 날마다 그날의 폴더(`dayNN-start`)를 새로 받아 그 폴더에서 실습합니다. 전날 자기 코드를 이어 쓰지 않습니다. 전날의 완성 상태가 그날 폴더에 들어 있습니다. 슬라이드의 실습 장 위쪽 검은 칩에 적힌 이름이 그날 여는 폴더 이름입니다.

오늘은 이 폴더(`day01-start`)를 IDE로 엽니다. 회원과 상품 기능은 완성돼 있고, 주문 기능은 뼈대만 있습니다. 강사의 화면을 보며 `TODO` 자리를 직접 채웁니다.
라이브 코딩 시간에는 손으로 직접 칩니다. 막히면 강사나 옆 사람에게 먼저 묻고, 그래도 안 풀릴 때 AI의 도움을 받습니다.

## 실행
```
.\gradlew.bat bootRun        # macOS·Linux: ./gradlew bootRun
```
JDK 21이 필요합니다 (`java -version`). 브라우저에서 http://localhost:8080/products 를 엽니다.

Docker도 지금 확인해 둡니다. 오늘은 쓰지 않고 내일 실습에서 DB를 띄울 때 씁니다.
```
docker version
docker compose version
```

## 안 될 때
| 증상 | 할 일 |
|---|---|
| `java -version` 이 21이 아니다 | JDK 21을 설치한다. 빌드 파일이 21로 고정돼 있어 17 이하만 있으면 빌드가 실패한다 |
| 21을 설치했는데 다른 버전이 나온다 | 환경 변수 `JAVA_HOME` 을 JDK 21 설치 폴더로 정하고 터미널을 새로 연다. PowerShell 에서 이 터미널만 바꾸려면 `$env:JAVA_HOME="C:\(JDK 21 설치 폴더)"` |
| 터미널에서는 되는데 IDE 에서 빌드가 실패한다 | IDE 의 Gradle JVM 을 21로 맞춘다. IntelliJ 는 Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JVM |
| `Port 8080 was already in use` | 8080을 쓰는 다른 프로그램을 끈다 |
| `docker version` 이 오류를 낸다 | Docker Desktop 이 켜져 있는지 본다. 설치돼 있지 않으면 오늘 안에 설치한다 |
| PowerShell 이 `.ps1` 실행을 막는다 ("이 시스템에서 스크립트를 실행할 수 없으므로…") | `powershell -ExecutionPolicy Bypass -File scripts\load-orders.ps1` 처럼 실행한다 |

## 실습 A
표의 순서 번호는 슬라이드 실습 장의 단계 번호와 같습니다. `2-3` 은 실습 A-2 의 3단계이고, 코드의 `TODO 2-3` 이 그 단계에서 채울 자리입니다. 한 단계에 채울 자리가 여럿이면 `TODO 2-3-1`, `TODO 2-3-2` 처럼 뒤에 번호를 하나 더 붙였습니다.

### A-1. 모놀리식을 받아서 실행한다
| 순서 | 할 일 |
|---|---|
| 1-1 | 배포받은 `day01-start` 폴더를 IDE로 연다 |
| 1-2 | `java -version` 으로 JDK 21인지 확인한다 (다르면 위의 "안 될 때") |
| 1-3 | `docker version`, `docker compose version` 이 나오는지 확인한다 (내일부터 쓴다) |
| 1-4 | `.\gradlew.bat bootRun` 으로 실행한다 (macOS·Linux: `./gradlew bootRun`) |
| 1-5 | 브라우저에서 `localhost:8080/products` 를 연다 |

확인: 상품 목록이 JSON으로 보인다. 회원 가입 요청이 201로 응답한다. 주문 요청은 아직 404가 나온다.

### A-2. 주문 기능을 같이 친다
| 순서 | 파일 | 할 일 |
|---|---|---|
| 2-1 | `order/Order.java` | 회원과 상품을 참조하는 주문 엔티티 |
| 2-2 | `order/OrderRepository.java` | 회원별 주문 조회 메서드 |
| 2-3 | `order/OrderResponse.java`, `order/OrderService.java` | `OrderResponse` 의 주석을 푼다. `OrderService`: 회원 확인 → 상품 확인 → 재고 차감 → 주문 저장 |
| 2-4 | `order/OrderController.java` | 주문 생성, 회원별 주문 조회 |
| 2-5 | `requests.http` | 요청을 보내 확인한다 |

확인: 주문 생성이 201로 응답한다. 주문한 만큼 상품 재고가 줄어든다. 없는 회원이나 재고 부족이면 오류 응답이 온다.

### A-3. 한 줄 고치고, 주문에만 부하를 준다
| 순서 | 파일 | 할 일 |
|---|---|---|
| 3-1 | `product/Product.java`, `ProductRequest.java`, `ProductResponse.java`, `ProductService.java`, `common/DataInitializer.java` | 상품에 원산지(`origin`) 항목을 추가한다. 이 단계는 `TODO` 표시가 없다. 강사의 화면을 보고 고친다 |
| 3-2 | | 다시 빌드하고 실행한다. 걸린 시간을 적는다 |
| 3-3 | `scripts/load-orders` | 주문 요청만 한꺼번에 보낸다 (아래 명령의 터미널 1) |
| 3-4 | `scripts/measure-products` | 부하 중에 상품 목록 조회 시간을 잰다 (터미널 2) |
| 3-5 | | 포트 8090으로 인스턴스를 하나 더 띄워 본다 (터미널 3) |

확인: 상품 한 줄을 고쳐도 전체가 다시 뜬다. 주문 부하가 상품 조회까지 느리게 만든다. 하나 더 띄우면 회원·상품까지 통째로 복제된다.

#### 실습 A-3 명령
터미널을 세 개 씁니다. 모두 이 폴더에서 실행합니다.
부하는 2분쯤 이어집니다. 그동안 터미널 2에서 조회 시간을 잽니다. 주문 한 건이 0.2초씩 걸리도록 해 둔 것(`OrderService` 의 `simulateProcessingTime()`)이 여기서 쌓입니다.
```
# 터미널 1: 주문 요청만 한꺼번에 보낸다 (macOS·Linux: sh scripts/load-orders.sh)
.\scripts\load-orders.ps1

# 터미널 2: 부하 전에 한 번, 부하 중에 한 번 상품 목록 조회 시간을 잰다 (macOS·Linux: sh scripts/measure-products.sh)
.\scripts\measure-products.ps1

# 터미널 3: 포트를 바꿔 인스턴스를 하나 더 띄운다
.\gradlew.bat bootRun --args='--server.port=8090'
```
부하 스크립트는 실습 A-2(주문 기능)를 마친 뒤에 실행합니다. 주문 기능이 없으면 요청이 모두 404로 끝나 부하가 걸리지 않습니다.
둘째 인스턴스는 http://localhost:8090/products 로 확인합니다. 주문만이 아니라 회원과 상품까지 통째로 하나 더 뜬 것을 봅니다.

## 실습 B (혼자 하기)
서비스가 커지면 어떻게 나눌지 한 장으로 그려 봅니다. 코드는 치지 않습니다.

| 순서 | 할 일 |
|---|---|
| B-1 | 쇼핑몰이 잘돼서 사용자와 기능이 계속 늘어난다고 가정한다 |
| B-2 | 앞으로 붙을 것 같은 기능을 두세 개 적는다 |
| B-3 | 지금의 회원·상품·주문과 함께 서비스를 몇 개로 나눌지 정한다 |
| B-4 | 서비스마다 갖는 데이터와 서비스 사이의 호출을 그린다 |
| B-5 | 나눈 이유와 나누지 않은 이유를 한 줄씩 적는다 |

완료 기준: 한 장짜리 그림이 있다. 나눈 이유를 조건(사용량, 변경 빈도, 팀)으로 말할 수 있다. 나누지 않은 것의 이유도 적었다.

## 질문지
`docs/day01-질문지.md` 를 채워 봅니다. 숙제가 아닙니다. 내일 1교시에 함께 확인합니다.
주문 기능을 끝까지 못 쳤으면 내일 시작 코드 `day02-start` 의 `shop-monolith/` 를 읽습니다. 오늘의 완성 상태가 들어 있습니다.
