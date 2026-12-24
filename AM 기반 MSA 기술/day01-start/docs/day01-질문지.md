# Day 1 질문지: 모놀리식 코드 읽기

이름: 

오늘 완성한 모놀리식 코드를 읽고 아래 네 가지를 적어 옵니다. 주문 기능을 끝까지 못 쳤으면 내일 시작 코드 `day02-start` 의 `shop-monolith/` 를 읽습니다. 오늘의 완성 상태가 들어 있습니다. 정답을 맞히는 것이 아닙니다. 내일 주문 서비스를 떼어 낼 때 무엇을 해야 하는지 미리 찾아보는 것입니다.

## ① 기능은 어디에 있는가

| 기능 | 패키지 | 테이블 | 클래스 |
| --- | --- | --- | --- |
| 회원 | `com.example.shop.member` | `members` | `Member`, `MemberController`, `MemberService`, `MemberRepository`, `MemberRequest`, `MemberResponse` |
| 상품 | `com.example.shop.product` | `products` | `Product`, `ProductController`, `ProductService`, `ProductRepository`, `ProductRequest`, `ProductResponse` |
| 주문 | `com.example.shop.order` | `orders` | `Order`, `OrderController`, `OrderService`, `OrderRepository`, `OrderRequest`, `OrderResponse` |

## ② 주문 한 건이 만들어지는 길

`POST /orders` 요청이 들어와서 응답이 나갈 때까지 거치는 클래스와 메서드를 순서대로 적습니다.

1. `OrderController.create()`가 `POST /orders` 요청을 받아 `OrderRequest`를 검증하고 `OrderService.create()`를 호출한다.
2. `OrderService.create()`에 진입할 때 `@Transactional`로 트랜잭션이 시작된다.
3. `MemberRepository.findById()`로 주문할 회원을 조회한다. 회원이 없으면 예외를 던진다.
4. `ProductRepository.findById()`로 주문할 상품을 조회한다. 상품이 없으면 예외를 던진다.
5. `OrderService.simulateProcessingTime()`으로 주문 처리 시간을 흉내 낸다.
6. `Product.decreaseStock()`으로 요청 수량만큼 재고를 차감한다. 조회한 `Product`는 영속 상태이므로 별도로 `save()`를 호출할 필요가 없다. JPA가 변경을 감지해 플러시할 때 `UPDATE`를 실행한다.
7. `Order.of()`가 상품 가격과 수량으로 총액을 계산해 주문을 만들고, `OrderRepository.save()`가 주문을 저장한다.
8. `OrderResponse.from()`이 주문 엔티티를 응답 객체로 변환한다. 서비스 호출이 정상 완료되면 트랜잭션을 커밋한다.
9. `OrderController.create()`가 응답 객체를 반환하면 Spring MVC가 JSON으로 변환해 `201 Created`로 응답한다.

현재 실습 코드의 `OrderService`에는 재고 차감 호출이 `reduceStock()`으로 적혀 있어 `Product`에 정의된 `decreaseStock()`과 이름이 다르다. `OrderResponse.from()`도 주석 상태라 위 순서는 실습 완성 상태를 기준으로 정리했다.

## ③ 기능끼리 서로 참조하는 곳

다른 기능의 클래스를 쓰는 곳을 모두 찾습니다. (다른 기능의 리포지토리 사용, 엔티티끼리의 연관관계, 다른 기능의 엔티티 메서드 호출)

| 어느 파일의 | 무엇이 | 어느 기능의 무엇을 쓰는가 |
| --- | --- | --- |
| `order/OrderService.java` | `memberRepository` 생성자 주입 및 `findById()` 호출 | 회원 기능의 `MemberRepository`와 `Member` |
| `order/OrderService.java` | `productRepository` 생성자 주입 및 `findById()` 호출 | 상품 기능의 `ProductRepository`와 `Product` |
| `order/OrderService.java` | 재고 차감 메서드 호출 | 상품 기능의 `Product.decreaseStock()` |
| `order/Order.java` | `@ManyToOne`으로 `member` 참조 | 회원 기능의 `Member` (`member_id`) |
| `order/Order.java` | `@ManyToOne`으로 `product` 참조 | 상품 기능의 `Product` (`product_id`) |
| `order/Order.java` | `Order.of()`에서 `product.getPrice()` 호출 | 상품 기능의 가격으로 주문 총액 계산 |
| `order/OrderResponse.java` | `order.getMember().getId()` 호출 | 회원 기능의 회원 ID |
| `order/OrderResponse.java` | `order.getProduct().getId()`, `order.getProduct().getName()` 호출 | 상품 기능의 상품 ID와 상품명 |

## ④ 주문만 떼어 낸다면

할인 행사로 주문이 열 배로 몰려서 주문 기능만 별도 애플리케이션으로 떼어 내기로 했습니다.

- ③에서 찾은 참조 가운데, 떼어 내면 그대로 쓸 수 없게 되는 것은 무엇입니까?
  - ③에 적은 회원·상품 리포지토리와 엔티티에 대한 직접 참조를 모두 그대로 쓸 수 없다.
- 재고 차감과 주문 저장은 지금 한 트랜잭션입니다. 떼어 내면 어떻게 됩니까?
  - 재고 차감과 주문 저장이 서로 다른 애플리케이션에서 실행되므로 기존처럼 하나의 트랜잭션으로 묶을 수 없다. 재고 차감 뒤 주문 저장이 실패하면 주문 쪽에서 롤백해도 재고는 복구되지 않아 데이터 정합성이 깨질 수 있다.
- 그 밖에 걸릴 것 같은 점을 한 가지 적습니다.
  - 상품 이름과 회원 정보가 다른 서버의 애플리케이션에 있으므로 주문 서비스에서 이 정보가 필요하면 해당 서비스에 별도로 요청해야 한다.
  - 주문이 별도 DB를 쓰면 회원·상품 테이블을 가리키던 외래 키를 그대로 사용할 수 없다. 주문에는 회원 ID와 상품 ID를 저장한다.