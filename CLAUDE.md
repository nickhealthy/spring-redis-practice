# spring-redis-practice

Redis 강의(상위 폴더 `Lession*.pdf`, Lession 1~16)를 마친 뒤 Spring Boot에서 Redis를 직접 써 보며 익히는 학습 프로젝트.
학습 규칙은 `~/Documents/dev/study/CLAUDE.md`의 1단계(공부)를 따르고, 진행 방식은 **따라하기 + 작은 연습**이다.

## 진행

- 로드맵(진행 상태·필요한 개념·AI 활용 가이드): https://claude.ai/artifact/8t4UYmdcauUZ1uk8xj48wo
- **현재 단계: Step 5a (Hash · List)** — Step 0~4 완료 (직렬화 2026-12-03, 세 방식 V1·V2·V3 모두 유지, 체크 질문 3개는 답변 전). Hash · List 예제(장바구니 `cart`, 최근 본 상품 `recent`)와 연습(회원 포인트 `member`)은 사용자가 타이핑할 차례. 남은 테스트 과제는 출석 3개·조회수 1개·동시 증가 도전, 인증번호 테스트의 `"000000"` 고정값 문제
- 복습에서 약했던 곳: 두 종류의 null(데이터 없음 vs 파이프라인), UTC↔한국 시각 환산 방향, 확인 후 행동(check-then-act) 경쟁
- 커리큘럼: 0 큰 그림 → 1 의존성 추가 → 2 연결 설정 → 3 String → 4 직렬화 → 5a Hash·List → 5b Set·Sorted Set → 6 Spring Cache → 7 테스트 자동화(Testcontainers) → 8 실무 체크리스트
- 단계 형식: 왜 필요한가 → 최소 개념 → 예제 코드 → 직접 확인(`.http` + redis-cli `MONITOR`/`TTL`/`TYPE`) → 연습 1개 → 체크 질문 2~3개 → 커밋
- 다음 단계 내용은 예고만 한다. 사용자가 "다음"이라고 하면 넘어간다
- **단계가 끝나면**(체크 질문까지 완료) 로드맵의 상태·완료일·필요한 개념(정의 포함)·체크 질문 요약·갱신 기록을 고쳐 다시 게시하고, 위 "현재 단계"를 갱신한다. AI 답을 검증한 사례가 실제로 생기면 가이드 탭의 검증 기록에 추가한다(실제로 확인한 것만)

## 역할

- 사용자: 예제·연습 코드를 직접 타이핑, 첫 디버깅, 커밋
- Claude: 학습 목표가 아닌 부분만 만든다. 골격·빌드 설정, 단계별 `.http` 파일, 느린 상품 저장소(Step 4·6에서 필요할 때), Testcontainers 기반 클래스(Step 7)
- 리뷰는 정답 코드보다 놓친 실패 경로를 질문으로 짚는다

## 실습 환경

- Redis: 강의 때 띄운 `my-redis` 컨테이너(`127.0.0.1:6379`)를 그대로 쓴다
- Spring이 보내는 명령 관찰: `docker exec -it my-redis redis-cli MONITOR`
  - MONITOR는 서버가 ASCII 밖 바이트를 `\xHH`로 바꿔 보낸다(`--raw`로 안 바뀜). 한글로 보려면 `docker exec my-redis redis-cli monitor | perl -pe 'BEGIN{$|=1} s/\\x([0-9a-f]{2})/chr(hex($1))/ge'`
  - 대화형 redis-cli의 GET에서 한글이 `\x..`로 보이면 `redis-cli --raw`로 접속한다
- 이 컨테이너에는 강의 실습 데이터가 남아 있을 수 있다. `FLUSHALL`·`FLUSHDB`는 사용자 확인 후에만 실행한다

## Stack

> 2026-11-27 골격 생성 시 빌드 파일·의존성 해석 결과로 확인한 값.

| 항목 | 버전 |
| --- | --- |
| Java | 21 (Gradle toolchain, Corretto 21.0.5). Gradle 자체는 JDK 17로 실행 |
| Spring Boot / Framework | 4.2.0 / 7.1.0 |
| Gradle | 9.9.2 (Kotlin DSL) |
| Tomcat | 11.0.27 |
| Jackson | 3.1.8 (`tools.jackson`) |
| Lombok | 1.18.48 (build 파일에 버전을 직접 적음. Boot 4.2.0 관리 버전과 같음) |
| Testcontainers | 2.0.5 (테스트용 Redis 이미지 `redis:8.10.2`로 고정) |
| Spring Data Redis / Lettuce | 4.2.0 / 7.8.0.RELEASE (전이 의존성: Netty 4.2.20, reactor-core 3.9.0) |
| Redis (로컬 `my-redis`) | 8.10.2 |

### 명령

| 용도 | 명령 |
| --- | --- |
| 빌드·테스트 | `./gradlew build` |
| 테스트만 | `./gradlew test` (Docker 실행 필요. 테스트 JVM 기본 시간대는 UTC) |
| 테스트 하나 | `./gradlew test --tests '*AttendanceServiceTest'` |
| 로컬 실행 | `./gradlew bootRun` (8080) |
| 의존성 확인 | `./gradlew dependencies --configuration runtimeClasspath` |

### 버전별 규칙

- **Boot 4 모듈 분리**: 웹 starter는 `spring-boot-starter-webmvc`, 테스트는 기능별 test starter(`spring-boot-starter-webmvc-test` 등)
- **설정 접두사**는 `spring.data.redis.*`다. Boot 2의 `spring.redis.*`는 동작하지 않는다
- **에러 응답 설정**은 `spring.web.error.*`다(Boot 4.0에서 `server.error.*`에서 바뀜, 옛 키는 적용 안 됨). 기본 `include-message=never`라 기본 에러 응답에는 예외 메시지가 나오지 않는다
- **만료 시간은 `Duration`으로**: `ValueOperations`의 `long, TimeUnit` 오버로드(`set`, `setIfAbsent`, `setIfPresent`, `setGet`)는 Spring Data Redis 4.1부터 deprecated. `Duration`이나 `Expiration`을 받는 메서드를 쓴다
- **Spring Data Redis 4 = Jackson 3**: `GenericJacksonJsonRedisSerializer`·`JacksonJsonRedisSerializer`를 쓴다. `GenericJackson2JsonRedisSerializer`·`Jackson2JsonRedisSerializer`는 deprecated. 새 Generic 직렬화기는 default typing이 기본으로 꺼져 있다 (공식 업그레이드 가이드)
- **Jackson 3** 코어·databind 패키지는 `tools.jackson.*`다. 애노테이션은 `com.fasterxml.jackson.annotation` 그대로
- **Jackson 3 예외는 unchecked**(`JacksonException extends RuntimeException`)라 try-catch 없이 쓴다. `JsonMapper`는 Boot가 등록한 빈을 주입받아 쓴다(`new JsonMapper()`로 만들면 앱 전체 Jackson 설정과 어긋남)
- **Testcontainers**: `GenericContainer`로 Redis를 띄우면 `@ServiceConnection(name = "redis")`로 이름을 지정해야 연결 정보가 주입된다 (Spring Boot 공식 문서)
- **Lettuce timeout**: `spring.data.redis.timeout`을 비우면 Boot가 commandTimeout을 설정하지 않아(`LettuceConnectionConfiguration` 161행) Lettuce 기본값인 60초 동안 기다린다 (2026-11-27 `docker pause` 실험으로 측정). 항상 명시한다
- **지연 연결**: `LettuceConnectionFactory`는 첫 명령 때 연결한다(`eagerInitialization = false`). Redis가 없어도 앱은 기동하므로 기동 성공 ≠ Redis 연결 성공
- **예외는 Spring 타입으로 잡는다**: Lettuce 예외는 `LettuceExceptionConverter`가 변환한다. 명령 timeout → `QueryTimeoutException`, 연결 실패 → `RedisConnectionFailureException`

### 컨벤션

- 패키지: `com.study.redis.<기능>` (예: `auth`, `product`)
- 계층: Controller(입력 형식 검증, 요청·응답 변환) → Service(Redis 로직). 연결 확인용 `connection` 패키지만 예외
- Lombok `@RequiredArgsConstructor`로 생성자 주입
- 설정 클래스는 `config` 패키지에 `*Config` 이름으로 둔다. 직접 등록하는 `RedisTemplate` 빈은 `redisTemplate`이라는 이름을 쓰지 않는다(Boot 기본 빈이 빠짐). 클래스 이름에서 나온 빈 이름과 `@Bean` 메서드 이름이 겹치면 기동이 실패한다
- Redis 키 이름: `도메인:식별자:속성` (예: `auth:code:01012345678`)
- 테스트 메서드명 `given…_when…_then…`, `@DisplayName`은 한국어
- 통합 테스트는 `support.RedisIntegrationTestSupport`를 상속한다 (테스트 컨테이너 Redis, 테스트마다 `flushDb`). 로컬 `my-redis`에 붙는 테스트를 만들지 않는다
- 현재 시각은 `Clock` 빈(`Clock.systemUTC()`)을 주입받는다. 비즈니스 날짜는 서비스에서 시간대를 명시해 구한다(`LocalDate.ofInstant(clock.instant(), ZONE)`). `LocalDate.now()`처럼 기본 시간대에 기대는 호출은 쓰지 않는다

### 운영 메모

- Docker Engine 20.10.22는 업스트림 지원이 끝난 버전이다. Testcontainers 2.0.5와는 동작함을 2026-12-02 테스트 실행으로 확인했다. Testcontainers가 이 Docker API 버전 지원을 끊으면 Docker 업그레이드가 필요하다
