# Day 4 시작 코드: 서비스 디스커버리 Eureka

Day 3 끝 상태(게이트웨이 + 프론트)에서 이어 갑니다. 오늘 채울 자리는 `TODO D4-1` ~ `D4-6` 입니다. 앞 날의 `TODO` 주석은 그대로 둡니다.
`service-discovery` 모듈은 Eureka 서버를 실행합니다. 대시보드는 `8761`과 `8762`에서 확인할 수 있습니다.

## 오늘 할 일
| 실습 | 하는 일 | 채울 곳 |
|---|---|---|
| A-1 | Eureka 서버 `service-discovery` 를 만들고 띄운다 (8761) | 새 폴더, `infra/compose.yaml` (TODO D4-1) |
| A-2 | 게이트웨이·모놀리식·주문 서비스를 Eureka 에 등록한다 | 세 서비스의 `build.gradle` (D4-2), `application.yml` (D4-3) |
| A-3 | 손으로 적은 인스턴스 목록과 헬스 체크를 지우고 Eureka 에서 목록을 받는다 | 게이트웨이 `application.yml` (D4-4), `build.gradle` (webclient 줄) |
| A-4 | 서비스끼리도 이름으로 부른다 (`@LoadBalanced`) | `common/RestClientConfig` (새 파일), 클라이언트 셋, yml 주소 (D4-5) |
| B | 주문 서비스를 3대로 늘리고 하나를 죽여 본다 | `infra/compose.yaml` (D4-6) |
| 자습 | Eureka 서버를 2대로 묶는다 (원하는 분만) | |

## 실행
```
.\service-discovery\gradlew.bat -p service-discovery bootJar   # A-1 뒤부터
.\gateway-service\gradlew.bat -p gateway-service bootJar     # macOS·Linux: ./gateway-service/gradlew -p gateway-service bootJar
.\shop-monolith\gradlew.bat -p shop-monolith bootJar
.\order-service\gradlew.bat -p order-service bootJar
docker compose -f infra/compose.yaml up -d --build
docker compose -f infra/compose.yaml ps
```
Eureka 를 더하기 전에는 일곱 개가 모두 `Up` 이면 됩니다.
대시보드: http://localhost:8761 · 프론트: http://localhost:3000 (게이트웨이 모드, 「주문 10건」으로 인스턴스가 나뉘는지 본다)
늘리기: `docker compose -f infra/compose.yaml up -d --scale order-service=3 --no-recreate`

## 자주 막히는 곳
| 증상 | 원인 |
|---|---|
| 띄우자마자 게이트웨이가 503, 주문이 `No instances available for shop-monolith` 로 500 | 목록을 아직 못 받았다. 30초마다 받는다. 1분 기다린다 |
| 대시보드에 등록이 안 되고 로그에 `BeanCurrentlyInCreationException … eurekaClient` | `@LoadBalanced` 빌더만 하나 만들었다. Eureka 클라이언트가 그 빌더를 집어 간다. 평범한 빌더(`@Primary`)를 하나 더 둔다 |
| 등록은 됐는데 부르면 연결이 안 된다 | `eureka.instance.prefer-ip-address: true` 가 없다. 컨테이너 ID 로 등록됐다 |
| `--scale` 하니 포트가 겹친다 | 주문 서비스의 `ports` 를 지우지 않았다. 바깥에서는 게이트웨이로만 들어온다 |
| 죽인 인스턴스로 한동안 요청이 가서 500 | 정상이다. 오늘의 한계다. 약 2~3분 뒤 빠진다 |
| 지운 order-service-2 컨테이너가 남아 있다 | `up -d --remove-orphans` |
