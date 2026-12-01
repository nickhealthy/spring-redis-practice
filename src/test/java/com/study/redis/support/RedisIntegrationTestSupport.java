package com.study.redis.support;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 실제 Redis(Testcontainers)로 검증하는 통합 테스트의 기반 클래스.
 * 상속한 테스트 클래스들은 같은 스프링 컨텍스트와 Redis 컨테이너 하나를 함께 쓴다.
 */
// host를 일부러 존재하지 않는 값으로 둔다. @ServiceConnection이 적용되지 않으면
// 로컬 my-redis(localhost:6379)를 비우는 대신 연결 실패로 끝나게 하려는 안전장치다
@SpringBootTest(properties = "spring.data.redis.host=redis-must-come-from-testcontainers")
@Import(TestcontainersConfiguration.class)
public abstract class RedisIntegrationTestSupport {

    @Autowired
    protected StringRedisTemplate redisTemplate;

    // 컨테이너는 테스트 클래스끼리 공유되므로, 앞 테스트가 남긴 키가 결과에 섞이지 않게 매번 비운다
    @BeforeEach
    protected void flushRedis() {
        redisTemplate.execute((RedisCallback<Void>) connection -> {
            connection.serverCommands().flushDb();
            return null;
        });
    }
}
