package com.study.redis.auth;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * 인증번호 발급 및 검증(TTL)
 * - 테스트를 짤 때 정해진 번호를 쓰는 가짜 생성기로 바꿔 끼움
 */
@Component
public class AuthCodeGenerator {

    private static final int CODE_BOUND = 1_000_000;

    // 인증번호는 예측할 수 없어야 하므로 Random 대신 SecureRandom
    private final SecureRandom secureRandom = new SecureRandom();

    public String generate() {
        return String.format("%06d", secureRandom.nextInt(CODE_BOUND));
    }
}
