package com.study.redis.product;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

/**
 * DB 대신 쓰는 상품 원본 저장소. 학습용이라 메모리에 상품 3개만 둔다.
 */
@Repository
public class FakeProductRepository {

    // 느린 DB 조회를 흉내 내는 지연 시간. 캐시를 붙였을 때 차이가 눈에 보이도록 크게 잡았다
    private static final Duration SIMULATED_LATENCY = Duration.ofSeconds(1);

    private final Map<Long, Product> store = new ConcurrentHashMap<>(Map.of(
            1L, new Product(1L, "무선 이어폰", 129_000L),
            2L, new Product(2L, "기계식 키보드", 89_000L),
            3L, new Product(3L, "27인치 모니터", 349_000L)));

    public Optional<Product> findById(long id) {
        simulateLatency();
        return Optional.ofNullable(store.get(id));
    }

    private void simulateLatency() {
        try {
            Thread.sleep(SIMULATED_LATENCY);
        } catch (InterruptedException e) {
            // 인터럽트 상태를 되살려 호출한 쪽이 중단 요청을 알 수 있게 한다
            Thread.currentThread().interrupt();
            throw new IllegalStateException("상품 조회 중 인터럽트되었습니다", e);
        }
    }
}
