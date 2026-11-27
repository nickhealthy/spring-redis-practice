package com.study.redis.connection;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * 연결 확인용 진단 엔드포인트
 */
@RestController
@RequestMapping("/redis")
@RequiredArgsConstructor
@Slf4j
public class RedisPingController {

    private final RedisConnectionFactory ConnectionFactory;
    private final ApplicationContext ac;

    @GetMapping("/ping")
    public String ping() {
        try (final RedisConnection connection = ConnectionFactory.getConnection()) {
            // org.springframework.data.redis.connection.lettuce.LettuceConnection
            log.info("connection = {}", connection.getClass());
            return connection.ping();
        }
    }

    @GetMapping("/beans")
    public void beans() {
        String[] beanNamesForType = ac.getBeanNamesForType(RedisTemplate.class);
        for (String bean : beanNamesForType) {
            // bean = redisTemplate
            // bean = stringRedisTemplate
            log.info("bean = {}", bean);
        }
    }

    @GetMapping("/beans/all")
    public Map<String, String> redisBeans() {
        Map<String, String> result = new TreeMap<>();
        for (String name : ac.getBeanDefinitionNames()) {
            String lower = name.toLowerCase();
            if (lower.contains("redis") || lower.contains("lettuce")) {
                Class<?> type = ac.getType(name);
                result.put(name, type == null ? "?" : type.getName());
            }
        }

        return result;
    }
}
