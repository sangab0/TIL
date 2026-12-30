# 게이트웨이 필터 (Day 5)

이 폴더에 전역 필터 네 개를 만든다. 셋 다 `GlobalFilter` 와 `Ordered` 를 구현한다. 숫자가 작을수록 먼저 실행된다.

- TODO D5-1. (실습 A-1) `RequestIdFilter` (순서 -3). 요청마다 ID 를 만들어 `X-Request-Id` 헤더로 서비스에 넘기고 응답 헤더에도 넣는다
- TODO D5-2. (실습 A-1) `LoggingFilter` (순서 -2). 요청 메서드·경로와 응답 상태·걸린 시간을 로그로 남긴다
- TODO D5-4. (실습 A-4) `JwtAuthenticationFilter` (순서 -1). `Authorization: Bearer 토큰` 을 확인하고 회원 ID 를 `X-User-Id` 로 넘긴다. 바깥에서 온 `X-User-Id` 는 지운다. 회원 가입, 로그인, 상품 조회, OPTIONS 는 토큰 없이 통과시킨다. 401 은 JSON 본문 `{"message": ..., "requestId": ...}` 으로 돌려준다
- (실습 A-4) `OwnerCheckFilter` (순서 0). `/members/{id}/orders` 의 id, `/orders` 의 `memberId` 파라미터가 `X-User-Id` 와 다르면 403 JSON `{"message": "본인의 주문만 볼 수 있습니다", "requestId": ...}`
