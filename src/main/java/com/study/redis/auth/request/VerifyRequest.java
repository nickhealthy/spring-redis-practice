package com.study.redis.auth.request;

public record VerifyRequest(
        String phone,
        String code
) {
}
