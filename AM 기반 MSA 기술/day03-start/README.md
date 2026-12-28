# Day 3 시작 코드: API Gateway

Day 2 수업 코드(`day02-수업코드`)에서 이어 갑니다. 더한 것은 두 가지입니다.
- `frontend/index.html`: 시연용 프론트. compose 의 `frontend`(nginx)가 http://localhost:3000 으로 보여 줍니다.
- 오늘 채울 자리 `TODO D3-1` ~ `D3-3`. Day 2 까지의 `TODO` 주석은 어디서 했는지 따라갈 수 있게 그대로 둡니다.

`gateway-service` 폴더는 없습니다. 오늘 수업에서 직접 만듭니다.

## 오늘 할 일
| 실습 | 하는 일 | 채울 곳 |
|---|---|---|
| A-1 | `gateway-service` 프로젝트를 만들고 컨테이너로 띄운다 (포트 8000) | 새 폴더, `infra/compose.yaml` (TODO D3-1) |
| A-2 | 주문은 주문 서비스로, 나머지는 모놀리식으로 보내는 경로를 만든다 | 게이트웨이 `application.yml`, `requests.http` (TODO D3-2) |
| A-3 | 내장 필터로 헤더를 붙이고 경로를 바꿔 쓴다 | 게이트웨이 `application.yml`, `OrderController` (TODO D3-3) |
| A-4 | CORS 와 타임아웃을 게이트웨이 한 곳에 둔다 | 게이트웨이 `application.yml` |
| B | 게이트웨이의 한계를 찾는다 (Weight 로 나눠 보기, 한 대 죽이기) | 게이트웨이 `application.yml` |
| 자습 | 같은 경로를 Java 설정(`RouteConfig`)으로 다시 만든다 (원하는 분만) | |

## 실행
명령은 모두 이 폴더 최상위에서 합니다. 코드를 고친 뒤에는 늘 **bootJar → up --build** 입니다.
```
.\shop-monolith\gradlew.bat -p shop-monolith bootJar     # macOS·Linux: ./shop-monolith/gradlew -p shop-monolith bootJar
.\order-service\gradlew.bat -p order-service bootJar
docker compose -f infra/compose.yaml up -d --build
docker compose -f infra/compose.yaml ps
```
게이트웨이를 더하기 전에는 여섯 개(프론트 포함)가 모두 `Up` 이면 됩니다.
게이트웨이를 만든 뒤에는 `.\gateway-service\gradlew.bat -p gateway-service bootJar` 도 합니다.
Day 2 폴더의 컨테이너가 떠 있으면 같은 이름(`shop`)이라 섞입니다. 먼저 `docker compose -p shop down` 을 합니다.

## 프론트
브라우저로 http://localhost:3000 을 엽니다.
- **직접 호출**: 서비스 주소 세 개(8080, 8081, 8082)를 직접 부릅니다. 브라우저가 CORS 로 막습니다. F12 → Console 에서 이유를 봅니다.
- **게이트웨이**: 8000 하나만 부릅니다. A-4 를 마치면 동작합니다.
- 「주문 10건」을 누르면 어느 인스턴스가 받았는지(`X-Served-By`) 막대로 보여 줍니다. A-3 을 마친 뒤부터 보입니다.

## 자주 막히는 곳
| 증상 | 원인 |
|---|---|
| `localhost:8000/products` 가 404 | 경로(routes)를 아직 안 적었다. A-1 끝의 정상 상태다 |
| 게이트웨이 로그에 `Tomcat` 이 보인다 | `spring-cloud-starter-gateway-server-webflux` 대신 webmvc 스타터를 넣었다 |
| 게이트웨이가 `Connection refused` | `uri` 에 `localhost` 를 적었다. 게이트웨이도 컨테이너라 `http://order-service:8081` 처럼 compose 서비스 이름을 쓴다 |
| `/orders` 가 모놀리식으로 가서 404 | `monolith-route`(`Path=/**`)가 먼저 맞았다. `order: 1` 을 붙이거나 맨 아래에 둔다 |
| 프론트가 게이트웨이 모드에서도 막힌다 | `globalcors` 의 `allowedOrigins` 가 `http://localhost:3000` 과 글자까지 같은지 본다 |
| 고쳤는데 그대로다 | bootJar 나 `--build` 를 빼먹었다 |
