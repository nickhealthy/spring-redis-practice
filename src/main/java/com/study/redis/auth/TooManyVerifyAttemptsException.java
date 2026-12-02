package com.study.redis.auth;

public class TooManyVerifyAttemptsException extends RuntimeException {
    public TooManyVerifyAttemptsException() {
        super("인증 시도 횟수를 초과했습니다. 인증번호를 다시 받아주세요.");
    }
}
