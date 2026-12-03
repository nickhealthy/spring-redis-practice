package com.study.redis.config;

import com.study.redis.product.Product;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Product> productRedisTemplate(RedisConnectionFactory connectionFactory,
                                                               JsonMapper jsonMapper) {
        RedisTemplate<String, Product> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory); // 어디에 연결할지
        redisTemplate.setKeySerializer(RedisSerializer.string()); // 키: 문자열 그대로
        redisTemplate.setValueSerializer(new JacksonJsonRedisSerializer<>(jsonMapper, Product.class)); // 값: Product <> JSON

        return redisTemplate;
    }
}
