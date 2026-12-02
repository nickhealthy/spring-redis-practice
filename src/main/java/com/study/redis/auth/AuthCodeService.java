package com.study.redis.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AuthCodeService {

    private static final String KEY_PREFIX = "auth:code:";
    // 문자를 받고 입력하기까지 충분하면서, 탈취되어도 오래 쓰지 못하게 짧게
    private static final Duration CODE_TTL = Duration.ofMinutes(3);

    private final StringRedisTemplate redisTemplate;
    private final AuthCodeGenerator codeGenerator;
    private final VerifyAttemptLimiter attemptLimiter;

    public String issue(String phone) {
        String code = codeGenerator.generate();
        redisTemplate.opsForValue().set(key(phone), code, CODE_TTL);
        attemptLimiter.reset(phone); // 새 번호에는 인증번호를 새로 준다.
        return code;
    }

    public boolean verify(String phone, String inputCode) {
        // 시도 횟수 체크, INCR 원자적 연산으로 스레드 안전
        if (!attemptLimiter.tryAcquire(phone)) {
            throw new TooManyVerifyAttemptsException();
        }

        String key = key(phone);
        String savedCode = redisTemplate.opsForValue().get(key);
        // 만료된 키를 GET하면 null이 반환되므로, "만료되었거나 발급한 적 없음" 처리
        if (savedCode == null || !savedCode.equals(inputCode)) {
            return false;
        }

        return Boolean.TRUE.equals(redisTemplate.delete(key)); // 한 번 사용한 인증번호는 다시 못 쓰게 지운다.
    }

    /**
     * 도메인:식별자:속성
     * @param phone
     * @return
     */
    private String key(String phone) {
        return KEY_PREFIX + phone;
    }


}
