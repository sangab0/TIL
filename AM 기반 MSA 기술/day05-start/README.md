# Day 5 시작 코드: 게이트웨이 필터와 인증

Day 4 끝 상태(Eureka + 게이트웨이 + 주문 서비스 두 대)에서 이어 갑니다. 오늘 채울 자리는 `TODO D5-1` ~ `D5-10` 입니다.

> **수업 코드**: 이 폴더는 수업에서 실습 C-3(요청 수 제한)까지 친 코드에, 수업에서 하지 않은 C-1·C-2 와 A-5 의 모놀리식 쪽 정리를 정답으로 채운 것입니다. **C-4(상품 캐시)는 다음 시간에 이어서 합니다** (`TODO D5-10` 은 그대로 둡니다).
프론트(`frontend/index.html`)는 오늘 판으로 바꿔 두었습니다. 로그인, 토큰 망가뜨리기, 다른 회원의 주문 보기(모놀리식·주문 서비스) 버튼이 있고, 실패하면 서버가 보낸 이유가 기록에 찍힙니다. 로그인은 A-2 를 마쳐야 동작합니다.

오전에는 토큰 확인을 **서비스마다** 넣어 봅니다(일부러 불편한 구조). 오후에는 그 확인을 **게이트웨이로 옮기고** 서비스의 확인 코드를 떼어 냅니다.
TODO 가 없는 단계(A-2 ②, A-3, B-3)는 새 파일을 만드는 단계입니다. 오후에 떼어 낼 코드라서 자리를 만들어 두지 않았습니다.

## 오늘 할 일
| 실습 | 하는 일 | 채울 곳 |
|---|---|---|
| A-1 | 게이트웨이 전역 필터: 요청 ID, 로그 | `gateway-service/.../gateway/filter/` (README 참고, D5-1·D5-2), 게이트웨이 `build.gradle` |
| A-2 ① | 모놀리식에 로그인(`POST /members/login`)과 JWT 발급 | 모놀리식 `build.gradle`, `application.yml`, `MemberController` 외 (D5-3) |
| A-2 ② | 모놀리식이 직접 확인: 토큰 없으면 401, 남의 `/members/{id}/orders` 는 403 | 모놀리식 `JwtProvider.verifyBearer`, `common/ForbiddenException`, `MemberController.orders` (새로) |
| A-3 | 주문 서비스는 주문마다 모놀리식 `GET /members/me` 에 토큰을 묻는다. 상품 확인은 재고 감소에 합친다 | 모놀리식 `/members/me` · 주문 서비스 `MemberClient.me`, `OrderController.create`, `OrderRequest.withMemberId`, `OrderService`·`ProductClient` (새로) |
| A-4 | 토큰 확인과 인가를 게이트웨이로 옮긴다 (401, 남의 것은 403) | `JwtAuthenticationFilter`·`OwnerCheckFilter`, 게이트웨이 `build.gradle`·`application.yml` (D5-4) |
| A-5 | 서비스의 확인 코드를 떼어 내고 `X-User-Id` 만 읽는다 | `OrderController` (D5-5), `MemberClient.me`·`/members/me`·`orders` 의 토큰 확인·`verifyBearer` 지우기 |
| B-1 | 모놀리식 포트를 닫는다 | `infra/compose.yaml` (D5-6) |
| B-3 | 화이트리스트: Eureka 에 등록된 곳에서 온 요청만 받는다 | 모놀리식·주문 서비스 `common/InternalOnlyFilter`, `application.yml` 의 `registry-refresh-single-vip-address` 삭제 (새로) |
| C-1 | 보안 헤더, 요청 크기 제한(1KB, 넘으면 413) | 게이트웨이 `application.yml` (D5-7) |
| C-2 | 주문 경로만 응답 제한 3초 (넘으면 504) | 게이트웨이 `application.yml` (D5-8) |
| C-3 | 회원마다 10초에 3건 (넘으면 429). 횟수는 게이트웨이 메모리에서 센다 | `gateway-service/.../gateway/ratelimit/` (README 참고), `application.yml` (D5-9) |
| C-4 | 상품 조회를 게이트웨이가 30초 동안 기억한다 (**다음 시간**) | 게이트웨이 `build.gradle`, `application.yml` (D5-10) |

## 실행
```
.\discovery-service\gradlew.bat -p discovery-service bootJar
.\gateway-service\gradlew.bat -p gateway-service bootJar     # macOS·Linux: ./gateway-service/gradlew -p gateway-service bootJar
.\shop-monolith\gradlew.bat -p shop-monolith bootJar
.\order-service\gradlew.bat -p order-service bootJar
docker compose -f infra/compose.yaml up -d --build
docker compose -f infra/compose.yaml ps
```
여덟 개가 모두 `Up` 이면 됩니다. 띄운 직후 1분쯤은 500·503 이 날 수 있습니다.
처음 데이터의 회원: `user@example.com` / `password1234` (회원 1). 남의 주문(403)을 시험하려면 `requests.http` 의 회원 가입으로 2번 회원(`kim@example.com`)을 먼저 만듭니다.
`requests.http` 에서 로그인 요청에 `# @name login` 을 붙이면, 아래 요청에서 `Authorization: Bearer {{login.response.body.accessToken}}` 로 그 토큰을 씁니다.
실습 C-1 의 큰 본문(2,040바이트)은 `scripts/big-order.json` 입니다: `curl.exe -i -X POST http://localhost:8000/orders -H "Content-Type: application/json" -H "Authorization: Bearer 토큰" --data-binary "@scripts/big-order.json"`

## 자주 막히는 곳
| 증상 | 원인 |
|---|---|
| 모든 요청이 401 | 열어 둘 길(가입, 로그인, 상품 조회, OPTIONS)을 빼먹었다 |
| 브라우저에서만 401 이 아니라 CORS 오류 | OPTIONS(사전 요청)를 열지 않았다 |
| 토큰이 있는데 401 | 게이트웨이와 모놀리식의 `jwt.secret` 이 다르다. 글자까지 같아야 한다 |
| `WeakKeyException` | 비밀 키가 너무 짧다. 32바이트(영문 32자) 이상 |
| 주문 서비스가 400 `X-User-Id` 없음 | 게이트웨이를 거치지 않았다. 또는 필터가 헤더를 안 붙였다 |
| 게이트웨이 컴파일 오류 `ServerHttpRequest` | `org.springframework.http.server.reactive.ServerHttpRequest` 를 import 한다 |
| 빌드는 되는데 VS Code 에 빨간 줄 | `build.gradle` 을 바꾼 뒤 명령 팔레트 → `Java: Reload Projects` |
| 로그인까지 401 | `isOpen` 의 경로 오타 (`/members/login`, 가입 `/members`) |
| 게이트웨이가 뜨다가 `Unable to find GatewayFilterFactory` | 필터 이름은 내장 이름 `RequestRateLimiter`. `rate-limiter`·`key-resolver` 철자와 빈 이름(클래스 이름 첫 글자 소문자)을 본다 |
| A-5 뒤 컴파일 오류 | 지운 메서드(`MemberClient.me`, `verifyBearer`)를 부르는 곳이 남았다 |
| 화이트리스트 뒤 게이트웨이 요청도 403 | 뜬 직후 Eureka 목록을 아직 못 받았다(30초쯤). 또는 `registry-refresh-single-vip-address` 를 안 지웠다 |
| 로그에 401 이 안 남는다 | 로그 필터 순서 숫자가 JWT 필터보다 크다 |
| 띄운 직후 500·503 | 목록을 받기 전이다. 1분 기다린다 |
| 크기 제한이 안 걸린다 (413 이 안 온다) | `RequestSize=1KB` 한 줄로 적었다. `name:` 과 `args.maxSize:` 로 나눠 적는다 |
| 요청 수 제한이 안 준다 (GET 이 계속 200) | 전역 캐시가 켜져 있다. `global-filter.local-response-cache.enabled: false` |
| 주문했는데 상품 재고가 그대로다 | 캐시다. 30초 뒤에 바뀐다 |
