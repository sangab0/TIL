# 요청 수 제한 (Day 5 실습 C-3)

게이트웨이의 내장 필터 `RequestRateLimiter` 에 두 가지를 넘긴다. 누구 기준으로 셀지(`KeyResolver`)와 어떻게 셀지(`RateLimiter`)다. 둘 다 `@Component` 로 빈을 만든다.

- TODO D5-9. (실습 C-3) `MemberKeyResolver` (`KeyResolver` 구현). 토큰 확인 필터가 붙인 `X-User-Id` 를 키로 돌려준다. 없으면 `Mono.empty()`
- TODO D5-9. (실습 C-3) `MemoryRateLimiter` (`RateLimiter<Object>` 구현). 키(경로 id + 회원 번호)마다 10초에 3건까지 `allowed`. `ConcurrentHashMap.compute` 로 센다. 응답 헤더 `X-RateLimit-Remaining` 에 남은 건수를 넣는다. `getConfig`, `getConfigClass`, `newConfig` 는 빈 값을 돌려준다
